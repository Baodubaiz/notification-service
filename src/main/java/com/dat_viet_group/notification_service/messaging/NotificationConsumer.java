package com.dat_viet_group.notification_service.messaging;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.dat_viet_group.notification_service.dto.event.NotificationDispatchEvent;
import com.dat_viet_group.notification_service.dto.mapper.NotificationMapper;
import com.dat_viet_group.notification_service.dto.response.UserNotificationResponse;
import com.dat_viet_group.notification_service.entity.Notification;
import com.dat_viet_group.notification_service.entity.NotificationType;
import com.dat_viet_group.notification_service.entity.UserNotification;
import com.dat_viet_group.notification_service.enums.NotificationCategory;
import com.dat_viet_group.notification_service.repository.NotificationRepository;
import com.dat_viet_group.notification_service.repository.NotificationTypeRepository;
import com.dat_viet_group.notification_service.repository.UserNotificationRepository;
import com.dat_viet_group.notification_service.service.impl.FcmPushService;
import com.dat_viet_group.notification_service.service.impl.NotificationEmailService;
import com.dat_viet_group.notification_service.service.impl.NotificationStreamService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationConsumer {

    private static final int MAX_TITLE = 255;

    private final NotificationRepository notificationRepository;
    private final NotificationTypeRepository notificationTypeRepository;
    private final UserNotificationRepository userNotificationRepository;
    private final NotificationMapper notificationMapper;
    private final NotificationStreamService streamService;
    private final NotificationEmailService emailService;
    private final FcmPushService fcmPushService;

    private final Map<NotificationCategory, Long> typeIds = new ConcurrentHashMap<>();

    @Transactional
    @RabbitListener(queues = "${app.rabbitmq.queue:notification.create.queue}")
    public void onNotificationEvent(NotificationDispatchEvent event) {
        if (event == null || event.getRecipients() == null || event.getRecipients().isEmpty()) {
            log.warn("Bỏ qua event thông báo rỗng hoặc không có người nhận");
            return;
        }
        if (StringUtils.hasText(event.getEventId())
                && notificationRepository.existsByEventId(event.getEventId().trim())) {
            log.info("Bỏ qua event thông báo trùng eventId={}", event.getEventId());
            return;
        }

        List<NotificationDispatchEvent.Recipient> distinctRecipients = deduplicate(event.getRecipients());
        if (distinctRecipients.isEmpty()) {
            return;
        }

        Notification n = new Notification();
        n.setEventId(StringUtils.hasText(event.getEventId()) ? event.getEventId().trim() : null);
        n.setNotificationType(resolveType(event));
        n.setCreatedBy(event.getCreatedBy());
        n.setTitle(truncate(event.getTitle()));
        n.setContent(event.getContent());
        n.setImage(event.getImage());
        n.setTargetType(event.getTargetType());
        n.setTargetId(event.getTargetId());
        n.setActionUrl(StringUtils.hasText(event.getActionUrl()) ? event.getActionUrl().trim() : null);
        n.setSendEmail(event.isSendEmail());
        n.setActive(true);

        Notification saved = notificationRepository.save(n);

        List<UserNotification> rows = distinctRecipients.stream().map(r -> {
            UserNotification un = new UserNotification();
            un.setUserId(r.getUserId());
            un.setNotification(saved);
            return un;
        }).toList();
        userNotificationRepository.saveAll(rows);

        UserNotificationResponse template = notificationMapper.toUserResponse(saved);
        rows.forEach(un -> {
            if (streamService.isOnline(un.getUserId())) {
                streamService.push(un.getUserId(), template.toBuilder().id(un.getId()).build());
            }
        });

        if (event.isSendEmail()) {
            emailService.sendAll(distinctRecipients, template);
        }
        if (event.isSendPush()) {
            fcmPushService.sendToRecipients(distinctRecipients, template);
        }

        log.info("Đã xử lý event thông báo #{} cho {} người nhận", saved.getId(), rows.size());
    }

    private List<NotificationDispatchEvent.Recipient> deduplicate(List<NotificationDispatchEvent.Recipient> raw) {
        Map<Long, NotificationDispatchEvent.Recipient> map = new LinkedHashMap<>();
        for (NotificationDispatchEvent.Recipient r : raw) {
            if (r != null && Objects.nonNull(r.getUserId())) {
                map.putIfAbsent(r.getUserId(), r);
            }
        }
        return List.copyOf(map.values());
    }

    private NotificationType resolveType(NotificationDispatchEvent event) {
        if (event.getNotificationTypeId() != null) {
            return notificationTypeRepository.findById(event.getNotificationTypeId())
                    .orElseGet(() -> resolveCategory(NotificationCategory.SYSTEM));
        }
        NotificationCategory category = event.getCategory() != null ? event.getCategory() : NotificationCategory.SYSTEM;
        return resolveCategory(category);
    }

    private NotificationType resolveCategory(NotificationCategory category) {
        Long cachedId = typeIds.get(category);
        if (cachedId != null) {
            var cached = notificationTypeRepository.findById(cachedId);
            if (cached.isPresent()) {
                return cached.get();
            }
            typeIds.remove(category);
        }
        NotificationType type = notificationTypeRepository.findFirstByName(category.getTypeName()).orElseGet(() -> {
            NotificationType created = new NotificationType();
            created.setName(category.getTypeName());
            created.setActive(true);
            return notificationTypeRepository.save(created);
        });
        typeIds.put(category, type.getId());
        return type;
    }

    private String truncate(String title) {
        String t = title == null ? "Thông báo" : title.trim();
        return t.length() <= MAX_TITLE ? t : t.substring(0, MAX_TITLE - 1) + "…";
    }
}
