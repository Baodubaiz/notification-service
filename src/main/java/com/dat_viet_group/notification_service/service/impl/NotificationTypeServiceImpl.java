package com.dat_viet_group.notification_service.service.impl;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dat_viet_group.notification_service.common.AppException;
import com.dat_viet_group.notification_service.common.ErrorCode;
import com.dat_viet_group.notification_service.dto.mapper.NotificationMapper;
import com.dat_viet_group.notification_service.dto.request.NotificationTypeRequest;
import com.dat_viet_group.notification_service.dto.response.NotificationTypeResponse;
import com.dat_viet_group.notification_service.entity.NotificationType;
import com.dat_viet_group.notification_service.repository.NotificationRepository;
import com.dat_viet_group.notification_service.repository.NotificationTypeRepository;
import com.dat_viet_group.notification_service.service.NotificationTypeService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class NotificationTypeServiceImpl implements NotificationTypeService {

    private final NotificationTypeRepository notificationTypeRepository;
    private final NotificationRepository notificationRepository;
    private final NotificationMapper notificationMapper;

    @Override
    @Transactional(readOnly = true)
    public List<NotificationTypeResponse> getActiveTypes() {
        return notificationTypeRepository.findAllActive().stream()
                .map(notificationMapper::toTypeResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationTypeResponse> getAll() {
        return notificationTypeRepository.findAllOrdered().stream()
                .map(notificationMapper::toTypeResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public NotificationTypeResponse getById(Long id) {
        return notificationMapper.toTypeResponse(findOrThrow(id));
    }

    @Override
    @Transactional
    public NotificationTypeResponse create(NotificationTypeRequest request) {
        NotificationType type = new NotificationType();
        type.setName(request.getName().trim());
        type.setActive(request.getIsActive() == null || request.getIsActive());
        return notificationMapper.toTypeResponse(notificationTypeRepository.save(type));
    }

    @Override
    @Transactional
    public NotificationTypeResponse update(Long id, NotificationTypeRequest request) {
        NotificationType type = findOrThrow(id);
        type.setName(request.getName().trim());
        if (request.getIsActive() != null) {
            type.setActive(request.getIsActive());
        }
        return notificationMapper.toTypeResponse(notificationTypeRepository.save(type));
    }

    @Override
    @Transactional
    public NotificationTypeResponse toggle(Long id) {
        NotificationType type = findOrThrow(id);
        type.setActive(!type.isActive());
        return notificationMapper.toTypeResponse(notificationTypeRepository.save(type));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        NotificationType type = findOrThrow(id);
        if (notificationRepository.existsByNotificationTypeId(id)) {
            throw new AppException(ErrorCode.NOTIFICATION_TYPE_IN_USE);
        }
        type.setDeletedAt(LocalDateTime.now());
        notificationTypeRepository.save(type);
    }

    private NotificationType findOrThrow(Long id) {
        return notificationTypeRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.NOTIFICATION_TYPE_NOT_FOUND));
    }
}
