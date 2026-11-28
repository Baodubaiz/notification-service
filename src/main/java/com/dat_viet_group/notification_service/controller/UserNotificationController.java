package com.dat_viet_group.notification_service.controller;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import com.dat_viet_group.notification_service.common.ApiResponse;
import com.dat_viet_group.notification_service.common.PageResponse;
import com.dat_viet_group.notification_service.config.JwtUserPrincipal;
import com.dat_viet_group.notification_service.dto.response.UnreadCountResponse;
import com.dat_viet_group.notification_service.dto.response.UserNotificationResponse;
import com.dat_viet_group.notification_service.service.UserNotificationService;
import com.dat_viet_group.notification_service.service.impl.NotificationStreamService;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/me/notifications")
@RequiredArgsConstructor
public class UserNotificationController {

    private final UserNotificationService userNotificationService;
    private final NotificationStreamService streamService;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<UserNotificationResponse>>> getMine(
            @RequestParam(required = false) Long typeId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal JwtUserPrincipal principal) {
        return ApiResponse.ok("Lấy danh sách thông báo thành công",
                userNotificationService.getMine(principal.userId(), typeId, page, size));
    }

    @GetMapping("/unread-count")
    public ResponseEntity<ApiResponse<UnreadCountResponse>> getUnreadCount(
            @AuthenticationPrincipal JwtUserPrincipal principal) {
        return ApiResponse.ok("Lấy số thông báo chưa đọc thành công",
                userNotificationService.getUnreadCount(principal.userId()));
    }

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream(
            @AuthenticationPrincipal JwtUserPrincipal principal,
            HttpServletResponse response) {
        response.setHeader("X-Accel-Buffering", "no");
        response.setHeader("Cache-Control", "no-cache");
        return streamService.subscribe(principal.userId());
    }

    @PatchMapping("/{id}/read")
    public ResponseEntity<ApiResponse<Void>> markRead(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtUserPrincipal principal) {
        userNotificationService.markRead(principal.userId(), id);
        return ApiResponse.ok("Đã đánh dấu đã đọc");
    }

    @PatchMapping("/read-all")
    public ResponseEntity<ApiResponse<Void>> markAllRead(
            @AuthenticationPrincipal JwtUserPrincipal principal) {
        userNotificationService.markAllRead(principal.userId());
        return ApiResponse.ok("Đã đánh dấu đã đọc tất cả");
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtUserPrincipal principal) {
        userNotificationService.delete(principal.userId(), id);
        return ApiResponse.ok("Đã xóa thông báo");
    }
}
