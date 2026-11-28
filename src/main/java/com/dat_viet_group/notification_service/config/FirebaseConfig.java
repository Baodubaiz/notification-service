package com.dat_viet_group.notification_service.config;

import java.io.ByteArrayInputStream;
import java.util.Base64;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.auth.oauth2.ServiceAccountCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.messaging.FirebaseMessaging;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class FirebaseConfig {

    @Value("${app.firebase.credentials-base64:}")
    private String credentialsBase64;

    private FirebaseMessaging messaging;

    @PostConstruct
    void init() {
        if (!StringUtils.hasText(credentialsBase64)) {
            log.warn("Chưa cấu hình FIREBASE_CREDENTIALS_BASE64: tắt FCM push");
            return;
        }
        try {
            byte[] json = Base64.getDecoder().decode(credentialsBase64.trim());
            GoogleCredentials credentials = GoogleCredentials.fromStream(new ByteArrayInputStream(json));
            FirebaseOptions.Builder builder = FirebaseOptions.builder()
                    .setCredentials(credentials)
                    .setHttpTransport(new NetHttpTransport());
            if (credentials instanceof ServiceAccountCredentials sa && StringUtils.hasText(sa.getProjectId())) {
                builder.setProjectId(sa.getProjectId());
            }
            FirebaseOptions options = builder.build();
            FirebaseApp app = FirebaseApp.getApps().isEmpty()
                    ? FirebaseApp.initializeApp(options)
                    : FirebaseApp.getInstance();
            messaging = FirebaseMessaging.getInstance(app);
            log.info("Đã khởi tạo Firebase cho project {}", app.getOptions().getProjectId());
        } catch (Exception e) {
            log.error("Khởi tạo Firebase thất bại, tắt FCM push: {}", e.getMessage());
        }
    }

    public Optional<FirebaseMessaging> messaging() {
        return Optional.ofNullable(messaging);
    }
}
