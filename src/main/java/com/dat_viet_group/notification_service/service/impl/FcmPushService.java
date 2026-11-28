package com.dat_viet_group.notification_service.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.dat_viet_group.notification_service.config.FirebaseConfig;
import com.dat_viet_group.notification_service.dto.event.NotificationDispatchEvent;
import com.dat_viet_group.notification_service.dto.response.UserNotificationResponse;
import com.google.firebase.messaging.BatchResponse;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.FirebaseMessagingException;
import com.google.firebase.messaging.MessagingErrorCode;
import com.google.firebase.messaging.MulticastMessage;
import com.google.firebase.messaging.SendResponse;
import com.google.firebase.messaging.WebpushConfig;
import com.google.firebase.messaging.WebpushFcmOptions;
import com.google.firebase.messaging.WebpushNotification;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class FcmPushService {

    private static final int BATCH = 500;

    private final FirebaseConfig firebaseConfig;

    @Value("${app.frontend-url:}")
    private String frontendUrl;

    public void sendToRecipients(List<NotificationDispatchEvent.Recipient> recipients, UserNotificationResponse n) {
        Optional<FirebaseMessaging> messaging = firebaseConfig.messaging();
        if (messaging.isEmpty() || recipients == null || recipients.isEmpty()) {
            return;
        }

        List<String> tokens = recipients.stream()
                .filter(r -> r != null && r.getFcmTokens() != null)
                .flatMap(r -> r.getFcmTokens().stream())
                .filter(StringUtils::hasText)
                .distinct()
                .toList();
        if (tokens.isEmpty()) {
            return;
        }

        WebpushConfig.Builder webpush = WebpushConfig.builder()
                .setNotification(WebpushNotification.builder()
                        .setTitle(n.getTitle())
                        .setBody(n.getContent())
                        .setIcon("/notification-icon.webp")
                        .build());

        String link = StringUtils.hasText(n.getActionUrl()) && StringUtils.hasText(frontendUrl)
                ? frontendUrl.replaceAll("/$", "") + n.getActionUrl()
                : null;
        if (link != null && link.startsWith("https://")) {
            webpush.setFcmOptions(WebpushFcmOptions.withLink(link));
        }
        WebpushConfig config = webpush.build();

        List<String> dead = new ArrayList<>();
        int success = 0;
        for (int i = 0; i < tokens.size(); i += BATCH) {
            List<String> batch = tokens.subList(i, Math.min(i + BATCH, tokens.size()));
            MulticastMessage message = MulticastMessage.builder()
                    .addAllTokens(batch)
                    .setWebpushConfig(config)
                    .putData("notificationId", String.valueOf(n.getNotificationId()))
                    .putData("actionUrl", n.getActionUrl() == null ? "" : n.getActionUrl())
                    .build();
            try {
                BatchResponse res = messaging.get().sendEachForMulticast(message);
                success += res.getSuccessCount();
                List<SendResponse> results = res.getResponses();
                for (int j = 0; j < results.size(); j++) {
                    FirebaseMessagingException err = results.get(j).getException();
                    if (err == null) {
                        continue;
                    }
                    MessagingErrorCode code = err.getMessagingErrorCode();
                    if (code == MessagingErrorCode.UNREGISTERED || code == MessagingErrorCode.INVALID_ARGUMENT) {
                        dead.add(batch.get(j));
                    } else {
                        log.warn("FCM gửi tới 1 thiết bị lỗi ({}): {}", code, err.getMessage());
                    }
                }
            } catch (FirebaseMessagingException e) {
                log.error("Gửi FCM thông báo #{} thất bại", n.getNotificationId(), e);
            }
        }
        log.info("FCM thông báo #{}: thành công {}/{} thiết bị", n.getNotificationId(), success, tokens.size());
        if (!dead.isEmpty()) {
            log.info("Phát hiện {} token FCM hỏng / hết hạn", dead.size());
        }
    }
}
