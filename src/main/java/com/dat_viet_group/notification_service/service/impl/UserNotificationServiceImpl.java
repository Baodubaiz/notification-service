package com.dat_viet_group.notification_service.service.impl;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dat_viet_group.notification_service.common.AppException;
import com.dat_viet_group.notification_service.common.ErrorCode;
import com.dat_viet_group.notification_service.common.PageResponse;
import com.dat_viet_group.notification_service.dto.mapper.NotificationMapper;
import com.dat_viet_group.notification_service.dto.response.UnreadCountResponse;
import com.dat_viet_group.notification_service.dto.response.UserNotificationResponse;
import com.dat_viet_group.notification_service.entity.UserNotification;
import com.dat_viet_group.notification_service.repository.UserNotificationRepository;
import com.dat_viet_group.notification_service.service.UserNotificationService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserNotificationServiceImpl implements UserNotificationService {

    private final UserNotificationRepository userNotificationRepository;
    private final NotificationMapper notificationMapper;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<UserNotificationResponse> getMine(Long userId, Long typeId, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100));
        Page<UserNotification> result = typeId == null
                ? userNotificationRepository.findMine(userId, pageable)
                : userNotificationRepository.findMineByType(userId, typeId, pageable);
        return PageResponse.from(result, notificationMapper::toUserResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public UnreadCountResponse getUnreadCount(Long userId) {
        Map<Long, Long> byType = new HashMap<>();
        for (Object[] row : userNotificationRepository.countUnreadGroupByType(userId)) {
            byType.put((Long) row[0], ((Number) row[1]).longValue());
        }
        return new UnreadCountResponse(userNotificationRepository.countUnread(userId), byType);
    }

    @Override
    @Transactional
    public void markRead(Long userId, Long userNotificationId) {
        UserNotification un = findMine(userId, userNotificationId);
        if (!un.isRead()) {
            un.setRead(true);
            un.setReadAt(LocalDateTime.now());
            userNotificationRepository.save(un);
        }
    }

    @Override
    @Transactional
    public void markAllRead(Long userId) {
        userNotificationRepository.markAllRead(userId, LocalDateTime.now());
    }

    @Override
    @Transactional
    public void delete(Long userId, Long userNotificationId) {
        UserNotification un = findMine(userId, userNotificationId);
        un.setDeleted(true);
        userNotificationRepository.save(un);
    }

    private UserNotification findMine(Long userId, Long id) {
        return userNotificationRepository.findMineById(id, userId)
                .orElseThrow(() -> new AppException(ErrorCode.NOTIFICATION_NOT_FOUND));
    }
}
