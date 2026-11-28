package com.dat_viet_group.notification_service.dto.mapper;

import org.springframework.stereotype.Component;

import com.dat_viet_group.notification_service.dto.response.NotificationResponse;
import com.dat_viet_group.notification_service.dto.response.NotificationTypeResponse;
import com.dat_viet_group.notification_service.dto.response.UserNotificationResponse;
import com.dat_viet_group.notification_service.entity.Notification;
import com.dat_viet_group.notification_service.entity.NotificationType;
import com.dat_viet_group.notification_service.entity.UserNotification;

@Component
public class NotificationMapper {

    public NotificationResponse toResponse(Notification n, long recipientCount, long readCount) {
        NotificationType type = n.getNotificationType();
        return NotificationResponse.builder()
                .id(n.getId())
                .notificationTypeId(type == null ? 0 : type.getId())
                .notificationTypeName(type == null ? null : type.getName())
                .createdBy(n.getCreatedBy())
                .title(n.getTitle())
                .content(n.getContent())
                .image(n.getImage())
                .targetType(n.getTargetType())
                .targetId(n.getTargetId())
                .actionUrl(n.getActionUrl())
                .isActive(n.isActive())
                .sendEmail(n.isSendEmail())
                .createdAt(n.getCreatedAt())
                .recipientCount(recipientCount)
                .readCount(readCount)
                .build();
    }

    public NotificationTypeResponse toTypeResponse(NotificationType t) {
        return new NotificationTypeResponse(t.getId(), t.getName(), t.isActive(), t.getCreatedAt());
    }

    public UserNotificationResponse toUserResponse(UserNotification un) {
        return toUserResponse(un.getNotification()).toBuilder()
                .id(un.getId())
                .isRead(un.isRead())
                .readAt(un.getReadAt())
                .build();
    }

    public UserNotificationResponse toUserResponse(Notification n) {
        NotificationType type = n.getNotificationType();
        return UserNotificationResponse.builder()
                .notificationId(n.getId())
                .title(n.getTitle())
                .content(n.getContent())
                .image(n.getImage())
                .targetType(n.getTargetType())
                .targetId(n.getTargetId())
                .actionUrl(n.getActionUrl())
                .createdAt(n.getCreatedAt())
                .notificationTypeId(type == null ? 0 : type.getId())
                .notificationTypeName(type == null ? null : type.getName())
                .build();
    }
}
