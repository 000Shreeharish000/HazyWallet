package com.hazywallet.api.service;

import com.hazywallet.api.dto.AuthRequest;
import com.hazywallet.api.dto.AuthResponse;
import com.hazywallet.api.dto.SignUpRequest;
import com.hazywallet.api.dto.UserDTO;
import com.hazywallet.api.entity.User;
import com.hazywallet.api.entity.UserStatus;
import com.hazywallet.api.entity.Wallet;
import com.hazywallet.api.entity.WalletStatus;
import com.hazywallet.api.exception.CustomException;
import com.hazywallet.api.exception.ResourceNotFoundException;
import com.hazywallet.api.mapper.DtoMapper;
import com.hazywallet.api.repository.UserRepository;
import com.hazywallet.api.repository.WalletRepository;
import com.hazywallet.api.security.JWTTokenProvider;
import com.hazywallet.api.security.UserPrincipal;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JWTTokenProvider tokenProvider;
    private final DtoMapper dtoMapper;

    public UserServiceImpl(
            UserRepository userRepository,
            WalletRepository walletRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JWTTokenProvider tokenProvider,
            DtoMapper dtoMapper) {
        this.userRepository = userRepository;
        this.walletRepository = walletRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.tokenProvider = tokenProvider;
        this.dtoMapper = dtoMapper;
    }

    @Override
    @Transactional
    public AuthResponse authenticateUser(AuthRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = tokenProvider.generateToken(authentication);
        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        User user = principal.getUser();

        return AuthResponse.builder()
                .token(jwt)
                .userId(user.getId())
                .email(user.getEmail())
                .name(user.getName())
                .role(user.getRole().name())
                .build();
    }

    @Override
    @Transactional
    public UserDTO registerUser(SignUpRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new CustomException("Email address already in use!");
        }

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .phone(request.getPhone())
                .role(request.getRole() != null ? request.getRole() : com.hazywallet.api.entity.UserRole.USER)
                .status(UserStatus.ACTIVE)
                .build();

        User savedUser = userRepository.save(user);

        // Auto-create wallet for new user
        Wallet wallet = Wallet.builder()
                .user(savedUser)
                .balance(new BigDecimal("1000.00")) // Give user starter balance of 1000 USD
                .currency("USD")
                .dailyLimit(new BigDecimal("5000.00"))
                .status(WalletStatus.ACTIVE)
                .build();
        
        walletRepository.save(wallet);

        return dtoMapper.toUserDTO(savedUser);
    }

    @Override
    @Transactional(readOnly = true)
    public UserDTO getUserProfile(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User profile not found with id: " + userId));
        return dtoMapper.toUserDTO(user);
    }
}
