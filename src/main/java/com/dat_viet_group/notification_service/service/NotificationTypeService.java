package com.dat_viet_group.notification_service.service;

import java.util.List;

import com.dat_viet_group.notification_service.dto.request.NotificationTypeRequest;
import com.dat_viet_group.notification_service.dto.response.NotificationTypeResponse;

public interface NotificationTypeService {
    List<NotificationTypeResponse> getActiveTypes();

    List<NotificationTypeResponse> getAll();

    NotificationTypeResponse getById(Long id);

    NotificationTypeResponse create(NotificationTypeRequest request);

    NotificationTypeResponse update(Long id, NotificationTypeRequest request);

    NotificationTypeResponse toggle(Long id);

    void delete(Long id);
}
