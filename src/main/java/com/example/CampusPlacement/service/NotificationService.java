package com.example.CampusPlacement.service;

import com.example.CampusPlacement.dto.NotificationDto;
import com.example.CampusPlacement.entity.Notification;
import com.example.CampusPlacement.entity.NotificationType;
import com.example.CampusPlacement.entity.PlacementDrive;
import com.example.CampusPlacement.entity.User;
import com.example.CampusPlacement.exception.BadRequestException;
import com.example.CampusPlacement.exception.ResourceNotFoundException;
import com.example.CampusPlacement.repository.NotificationRepository;
import com.example.CampusPlacement.repository.PlacementDriveRepository;
import com.example.CampusPlacement.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final PlacementDriveRepository driveRepository;
    private final DtoMapper mapper;

    public NotificationService(NotificationRepository notificationRepository,
                               UserRepository userRepository,
                               PlacementDriveRepository driveRepository,
                               DtoMapper mapper) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
        this.driveRepository = driveRepository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<NotificationDto> getNotificationsForUser(String email, boolean isAdmin) {
        if (isAdmin) {
            return notificationRepository.findAllByOrderByCreatedAtDesc().stream()
                    .map(mapper::toNotificationDto)
                    .toList();
        }
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return notificationRepository.findVisibleForUser(user.getId(), user.getRole().name()).stream()
                .map(mapper::toNotificationDto)
                .toList();
    }

    @Transactional
    public NotificationDto createNotification(NotificationDto dto) {
        Notification notification = new Notification();
        notification.setTitle(dto.getTitle().trim());
        notification.setMessage(dto.getMessage().trim());
        notification.setType(parseType(dto.getType()));
        notification.setTargetRole(dto.getTargetRole() != null && !dto.getTargetRole().isBlank()
                ? dto.getTargetRole().trim().toUpperCase() : "STUDENT");

        if (dto.getTargetUserId() != null) {
            User targetUser = userRepository.findById(dto.getTargetUserId())
                    .orElseThrow(() -> new ResourceNotFoundException("Target user not found"));
            notification.setTargetUser(targetUser);
        }
        if (dto.getDriveId() != null) {
            PlacementDrive drive = driveRepository.findById(dto.getDriveId())
                    .orElseThrow(() -> new ResourceNotFoundException("Drive not found"));
            notification.setDrive(drive);
        }

        return mapper.toNotificationDto(notificationRepository.save(notification));
    }

    @Transactional
    public NotificationDto markAsRead(Long id) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found with ID: " + id));
        notification.setRead(true);
        return mapper.toNotificationDto(notificationRepository.save(notification));
    }

    private NotificationType parseType(String raw) {
        if (raw == null || raw.isBlank()) return NotificationType.GENERAL;
        try {
            return NotificationType.valueOf(raw.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid notification type: " + raw);
        }
    }
}
