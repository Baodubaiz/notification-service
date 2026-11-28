package com.dat_viet_group.notification_service.dto.event;

import java.util.List;

import com.dat_viet_group.notification_service.enums.NotificationCategory;
import com.dat_viet_group.notification_service.enums.TargetType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationDispatchEvent {

    private String eventId;
    private NotificationCategory category;
    private Long notificationTypeId;
    private Long createdBy;
    private String title;
    private String content;
    private String image;
    private TargetType targetType;
    private Long targetId;
    private String actionUrl;
    private boolean sendEmail;
    @Builder.Default
    private boolean sendPush = true;
    private List<Recipient> recipients;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Recipient {
        private Long userId;
        private String email;
        private String fullName;
        private List<String> fcmTokens;
    }
}
