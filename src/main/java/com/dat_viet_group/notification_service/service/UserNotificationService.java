package com.dat_viet_group.notification_service.service;

import com.dat_viet_group.notification_service.common.PageResponse;
import com.dat_viet_group.notification_service.dto.response.UnreadCountResponse;
import com.dat_viet_group.notification_service.dto.response.UserNotificationResponse;

public interface UserNotificationService {
    PageResponse<UserNotificationResponse> getMine(Long userId, Long typeId, int page, int size);

    UnreadCountResponse getUnreadCount(Long userId);

    void markRead(Long userId, Long userNotificationId);

    void markAllRead(Long userId);

    void delete(Long userId, Long userNotificationId);
}
