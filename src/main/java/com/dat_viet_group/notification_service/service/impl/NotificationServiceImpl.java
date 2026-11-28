package com.dat_viet_group.notification_service.service.impl;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.dat_viet_group.notification_service.common.AppException;
import com.dat_viet_group.notification_service.common.ErrorCode;
import com.dat_viet_group.notification_service.common.PageResponse;
import com.dat_viet_group.notification_service.dto.mapper.NotificationMapper;
import com.dat_viet_group.notification_service.dto.request.CreateNotificationRequest;
import com.dat_viet_group.notification_service.dto.request.UpdateNotificationRequest;
import com.dat_viet_group.notification_service.dto.response.NotificationResponse;
import com.dat_viet_group.notification_service.entity.Notification;
import com.dat_viet_group.notification_service.entity.NotificationType;
import com.dat_viet_group.notification_service.entity.UserNotification;
import com.dat_viet_group.notification_service.repository.NotificationRepository;
import com.dat_viet_group.notification_service.repository.NotificationTypeRepository;
import com.dat_viet_group.notification_service.repository.UserNotificationRepository;
import com.dat_viet_group.notification_service.service.NotificationService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final NotificationTypeRepository notificationTypeRepository;
    private final UserNotificationRepository userNotificationRepository;
    private final NotificationMapper notificationMapper;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<NotificationResponse> getAll(Long typeId, String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100),
                Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Notification> result = notificationRepository.findAll(NotificationRepository.filter(typeId, keyword),
                pageable);

        Map<Long, long[]> stats = new HashMap<>();
        List<Long> ids = result.getContent().stream().map(Notification::getId).toList();
        if (!ids.isEmpty()) {
            for (Object[] row : userNotificationRepository.countStatsByNotificationIds(ids)) {
                stats.put((Long) row[0], new long[] { toLong(row[1]), toLong(row[2]) });
            }
        }
        return PageResponse.from(result, n -> {
            long[] s = stats.getOrDefault(n.getId(), new long[2]);
            return notificationMapper.toResponse(n, s[0], s[1]);
        });
    }

    @Override
    @Transactional(readOnly = true)
    public NotificationResponse getById(Long id) {
        return toResponse(findOrThrow(id));
    }

    @Override
    @Transactional
    public NotificationResponse create(CreateNotificationRequest request, Long adminId) {
        NotificationType type = notificationTypeRepository.findById(request.getNotificationTypeId())
                .orElseThrow(() -> new AppException(ErrorCode.NOTIFICATION_TYPE_NOT_FOUND));

        List<Long> receivers = request.getUserIds().stream()
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (receivers.isEmpty()) {
            throw new AppException(ErrorCode.NOTIFICATION_NO_RECEIVER);
        }

        Notification n = new Notification();
        n.setNotificationType(type);
        n.setCreatedBy(adminId);
        n.setTitle(request.getTitle().trim());
        n.setContent(request.getContent());
        n.setImage(request.getImage());
        n.setTargetType(request.getTargetType());
        n.setTargetId(request.getTargetId());
        n.setActionUrl(StringUtils.hasText(request.getActionUrl()) ? request.getActionUrl().trim() : null);
        n.setSendEmail(request.isSendEmail());
        n.setActive(true);
        Notification saved = notificationRepository.save(n);

        List<UserNotification> rows = receivers.stream().map(userId -> {
            UserNotification un = new UserNotification();
            un.setUserId(userId);
            un.setNotification(saved);
            return un;
        }).toList();
        userNotificationRepository.saveAll(rows);

        return notificationMapper.toResponse(saved, rows.size(), 0);
    }

    @Override
    @Transactional
    public NotificationResponse update(Long id, UpdateNotificationRequest request) {
        Notification n = findOrThrow(id);
        if (request.getNotificationTypeId() != null) {
            n.setNotificationType(notificationTypeRepository.findById(request.getNotificationTypeId())
                    .orElseThrow(() -> new AppException(ErrorCode.NOTIFICATION_TYPE_NOT_FOUND)));
        }
        if (request.getTitle() != null) {
            n.setTitle(request.getTitle().trim());
        }
        if (request.getContent() != null) {
            n.setContent(request.getContent());
        }
        if (request.getImage() != null) {
            n.setImage(request.getImage());
        }
        if (request.getTargetType() != null) {
            n.setTargetType(request.getTargetType());
        }
        if (request.getTargetId() != null) {
            n.setTargetId(request.getTargetId());
        }
        if (request.getActionUrl() != null) {
            n.setActionUrl(StringUtils.hasText(request.getActionUrl()) ? request.getActionUrl().trim() : null);
        }
        return toResponse(notificationRepository.save(n));
    }

    @Override
    @Transactional
    public NotificationResponse toggle(Long id) {
        Notification n = findOrThrow(id);
        n.setActive(!n.isActive());
        return toResponse(notificationRepository.save(n));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Notification n = findOrThrow(id);
        n.setDeletedAt(LocalDateTime.now());
        notificationRepository.save(n);
        userNotificationRepository.markDeletedByNotificationId(id);
    }

    private Notification findOrThrow(Long id) {
        return notificationRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.NOTIFICATION_NOT_FOUND));
    }

    private NotificationResponse toResponse(Notification n) {
        long[] s = new long[2];
        for (Object[] row : userNotificationRepository.countStatsByNotificationIds(List.of(n.getId()))) {
            s = new long[] { toLong(row[1]), toLong(row[2]) };
        }
        return notificationMapper.toResponse(n, s[0], s[1]);
    }

    private long toLong(Object value) {
        return value == null ? 0 : ((Number) value).longValue();
    }
}
