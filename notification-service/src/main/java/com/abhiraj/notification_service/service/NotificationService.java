package com.abhiraj.notification_service.service;

import com.abhiraj.notification_service.dto.NotificationRequest;
import com.abhiraj.notification_service.dto.NotificationResponse;
import com.abhiraj.notification_service.entity.Notification;
import com.abhiraj.notification_service.enums.NotificationStatus;
import com.abhiraj.notification_service.exception.NotificatioNotFoundException;
import com.abhiraj.notification_service.repository.NotificationRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@AllArgsConstructor
public class NotificationService {
    private final NotificationRepository notificationRepository;

    @Transactional
    public NotificationResponse createNotification(NotificationRequest request){
        Notification notification = new Notification();
        notification.setUserId(request.getUserId());
        notification.setTitle(request.getTitle());
        notification.setMessage(request.getMessage());
        notification.setType(request.getType());
        notification.setStatus(NotificationStatus.UNREAD);
        Notification savedResp = notificationRepository.save(notification);
        return mapToResponse(savedResp);
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> getNotificationByUserId(Long userId){
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> getUnreadNotifications(Long userId){
        return notificationRepository.findByUserIdAndStatusOrderByCreatedAtDesc(userId,NotificationStatus.UNREAD)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional
    public NotificationResponse markAsRead(Long notificationId){
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() ->
                    new NotificatioNotFoundException("Notification with id "+notificationId+" is not found"));
        if(notification.getStatus() == NotificationStatus.UNREAD){
            notification.setStatus(NotificationStatus.READ);
            notification.setReadAt(LocalDateTime.now());
        }
        Notification updateNotification = notificationRepository.save(notification);
        return mapToResponse(updateNotification);
    }

    private NotificationResponse mapToResponse(Notification notification){
        return new NotificationResponse(
                notification.getId(),
                notification.getUserId(),
                notification.getTitle(),
                notification.getMessage(),
                notification.getType(),
                notification.getStatus(),
                notification.getCreatedAt(),
                notification.getReadAt()
        );
    }
}
