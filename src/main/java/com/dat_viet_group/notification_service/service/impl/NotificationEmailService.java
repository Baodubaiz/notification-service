package com.dat_viet_group.notification_service.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.util.HtmlUtils;

import com.dat_viet_group.notification_service.dto.event.NotificationDispatchEvent;
import com.dat_viet_group.notification_service.dto.response.UserNotificationResponse;

import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationEmailService {

    private final JavaMailSender mailSender;

    @Value("${app.mail.from:}")
    private String from;

    @Value("${app.frontend-url:}")
    private String frontendUrl;

    @Value("${spring.mail.username:}")
    private String mailUsername;

    public void sendAll(List<NotificationDispatchEvent.Recipient> recipients, UserNotificationResponse notification) {
        if (recipients == null || recipients.isEmpty()) {
            return;
        }
        if (!StringUtils.hasText(senderAddress())) {
            log.warn("Chưa cấu hình MAIL_USERNAME/MAIL_FROM: bỏ qua gửi email cho thông báo #{}",
                    notification.getNotificationId());
            return;
        }

        List<NotificationDispatchEvent.Recipient> valid = recipients.stream()
                .filter(r -> r != null && StringUtils.hasText(r.getEmail()))
                .toList();
        if (valid.isEmpty()) {
            log.warn("Thông báo #{}: không người nhận nào có email, bỏ qua gửi mail",
                    notification.getNotificationId());
            return;
        }

        int sent = 0;
        for (NotificationDispatchEvent.Recipient receiver : valid) {
            try {
                sendOne(receiver.getEmail().trim(), receiver.getFullName(), notification);
                sent++;
            } catch (Exception e) {
                log.error("Gửi email thông báo #{} tới {} thất bại",
                        notification.getNotificationId(), receiver.getEmail(), e);
            }
        }
        log.info("Đã gửi email thông báo #{} tới {}/{} người",
                notification.getNotificationId(), sent, valid.size());
    }

    public String sendTest(String toEmail) throws Exception {
        UserNotificationResponse sample = UserNotificationResponse.builder()
                .title("Email thử nghiệm thông báo")
                .content("Nếu bạn nhận được email này, chức năng gửi email thông báo đang hoạt động bình thường.")
                .notificationTypeName("Hệ thống")
                .actionUrl("/account/notifications")
                .build();
        sendOne(toEmail, null, sample);
        return senderAddress();
    }

    private void sendOne(String email, String name, UserNotificationResponse notification) throws Exception {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, "UTF-8");
        helper.setFrom(senderAddress());
        helper.setTo(email);
        helper.setSubject("[HubTech] " + notification.getTitle());
        helper.setText(buildBody(name, notification), true);
        mailSender.send(message);
    }

    private String senderAddress() {
        return StringUtils.hasText(from) ? from : mailUsername;
    }

    private String buildBody(String name, UserNotificationResponse n) {
        String link = null;
        if (StringUtils.hasText(n.getActionUrl())) {
            if (n.getActionUrl().startsWith("http")) {
                link = n.getActionUrl();
            } else if (StringUtils.hasText(frontendUrl)) {
                link = frontendUrl.replaceAll("/$", "") + n.getActionUrl();
            }
        }
        String content = HtmlUtils.htmlEscape(n.getContent() == null ? "" : n.getContent()).replace("\n", "<br/>");
        return """
                <div style="font-family:Arial,sans-serif;max-width:560px;margin:0 auto;color:#1f2937">
                  <div style="background:#6d28d9;color:#fff;padding:16px 24px;border-radius:12px 12px 0 0">
                    <b>HubTech</b> · %s
                  </div>
                  <div style="border:1px solid #e5e7eb;border-top:0;padding:24px;border-radius:0 0 12px 12px">
                    <p>Chào %s,</p>
                    <h2 style="font-size:18px;margin:16px 0 8px">%s</h2>
                    <p style="line-height:1.6">%s</p>
                    %s
                    <p style="margin-top:24px;font-size:12px;color:#6b7280">
                      Bạn nhận email này vì có thông báo mới trên tài khoản HubTech của bạn.
                    </p>
                  </div>
                </div>
                """.formatted(
                HtmlUtils.htmlEscape(n.getNotificationTypeName() == null ? "Thông báo" : n.getNotificationTypeName()),
                HtmlUtils.htmlEscape(StringUtils.hasText(name) ? name : "bạn"),
                HtmlUtils.htmlEscape(n.getTitle()),
                content,
                link == null ? ""
                        : "<a href=\"" + HtmlUtils.htmlEscape(link) + "\" style=\"display:inline-block;margin-top:12px;"
                                + "background:#6d28d9;color:#fff;padding:10px 20px;border-radius:999px;text-decoration:none\">"
                                + "Xem chi tiết</a>");
    }
}
