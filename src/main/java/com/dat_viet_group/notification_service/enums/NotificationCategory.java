package com.dat_viet_group.notification_service.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum NotificationCategory {
    RECRUITMENT("Tuyển dụng"),
    EVENT("Sự kiện"),
    COMMUNITY("Cộng đồng"),
    PROJECT("Dự án & tin tức"),
    SYSTEM("Hệ thống");

    private final String typeName;
}
