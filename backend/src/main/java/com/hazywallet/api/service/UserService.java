package com.hazywallet.api.service;

import com.hazywallet.api.dto.AuthRequest;
import com.hazywallet.api.dto.AuthResponse;
import com.hazywallet.api.dto.SignUpRequest;
import com.hazywallet.api.dto.UserDTO;

public interface UserService {
    AuthResponse authenticateUser(AuthRequest request);
    UserDTO registerUser(SignUpRequest request);
    UserDTO getUserProfile(Long userId);
}
