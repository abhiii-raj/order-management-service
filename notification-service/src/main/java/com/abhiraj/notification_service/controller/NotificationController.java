package com.abhiraj.notification_service.controller;

import com.abhiraj.notification_service.dto.NotificationRequest;
import com.abhiraj.notification_service.dto.NotificationResponse;
import com.abhiraj.notification_service.service.NotificationService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@AllArgsConstructor
public class NotificationController {
    private final NotificationService notificationService;

    @PostMapping
    public ResponseEntity<NotificationResponse> createNotification(@Valid @RequestBody NotificationRequest notificationRequest){
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(notificationService.createNotification(notificationRequest));
    }

    @GetMapping("{/id}")
    public ResponseEntity<List<NotificationResponse>> getNotificationByUserId(@PathVariable Long userId){
        return ResponseEntity.ok(notificationService.getNotificationByUserId(userId));
    }

    @GetMapping("{/id}")
    public ResponseEntity<List<NotificationResponse>> getUnreadNotifications(@PathVariable Long userId){
        return ResponseEntity.ok(notificationService.getUnreadNotifications(userId));
    }

    @PatchMapping("/{id}/read")
    public ResponseEntity<NotificationResponse> markAsRead(@PathVariable Long notificationId){
        return ResponseEntity.ok(notificationService.markAsRead(notificationId));
    }
}
