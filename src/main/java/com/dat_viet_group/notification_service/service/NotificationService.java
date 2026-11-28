package com.dat_viet_group.notification_service.service;

import com.dat_viet_group.notification_service.common.PageResponse;
import com.dat_viet_group.notification_service.dto.request.CreateNotificationRequest;
import com.dat_viet_group.notification_service.dto.request.UpdateNotificationRequest;
import com.dat_viet_group.notification_service.dto.response.NotificationResponse;

public interface NotificationService {
    PageResponse<NotificationResponse> getAll(Long typeId, String keyword, int page, int size);

    NotificationResponse getById(Long id);

    NotificationResponse create(CreateNotificationRequest request, Long adminId);

    NotificationResponse update(Long id, UpdateNotificationRequest request);

    NotificationResponse toggle(Long id);

    void delete(Long id);
}
