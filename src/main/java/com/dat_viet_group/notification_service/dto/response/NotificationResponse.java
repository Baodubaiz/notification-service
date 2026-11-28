package com.dat_viet_group.notification_service.dto.response;

import java.time.LocalDateTime;

import com.dat_viet_group.notification_service.enums.TargetType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationResponse {
    private long id;
    private long notificationTypeId;
    private String notificationTypeName;
    private Long createdBy;
    private String title;
    private String content;
    private String image;
    private TargetType targetType;
    private Long targetId;
    private String actionUrl;
    private Boolean isActive;
    private boolean sendEmail;
    private LocalDateTime createdAt;
    private long recipientCount;
    private long readCount;
}
