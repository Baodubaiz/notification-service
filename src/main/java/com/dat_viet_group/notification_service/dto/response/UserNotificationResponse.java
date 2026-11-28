package com.dat_viet_group.notification_service.dto.response;

import java.time.LocalDateTime;

import com.dat_viet_group.notification_service.enums.TargetType;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class UserNotificationResponse {
    private long id;
    @JsonProperty("isRead")
    private boolean isRead;
    private LocalDateTime readAt;
    private long notificationId;
    private String title;
    private String content;
    private String image;
    private TargetType targetType;
    private Long targetId;
    private String actionUrl;
    private LocalDateTime createdAt;
    private long notificationTypeId;
    private String notificationTypeName;
}
