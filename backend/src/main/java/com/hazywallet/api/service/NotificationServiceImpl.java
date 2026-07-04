package com.hazywallet.api.service;

import com.hazywallet.api.dto.NotificationDTO;
import com.hazywallet.api.entity.Notification;
import com.hazywallet.api.entity.NotificationStatus;
import com.hazywallet.api.exception.ResourceNotFoundException;
import com.hazywallet.api.mapper.DtoMapper;
import com.hazywallet.api.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final DtoMapper dtoMapper;

    public NotificationServiceImpl(NotificationRepository notificationRepository, DtoMapper dtoMapper) {
        this.notificationRepository = notificationRepository;
        this.dtoMapper = dtoMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationDTO> getUserNotifications(Long userId) {
        return notificationRepository.findByUser_IdOrderByCreatedAtDesc(userId).stream()
                .map(dtoMapper::toNotificationDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void markAsRead(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification alert not found"));
        notification.setStatus(NotificationStatus.READ);
        notificationRepository.save(notification);
    }

    @Override
    @Transactional
    public void markAllAsRead(Long userId) {
        List<Notification> alerts = notificationRepository.findByUser_IdOrderByCreatedAtDesc(userId);
        for (Notification notification : alerts) {
            notification.setStatus(NotificationStatus.READ);
        }
        notificationRepository.saveAll(alerts);
    }
}
