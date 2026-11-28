package com.dat_viet_group.notification_service.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.dat_viet_group.notification_service.common.ApiResponse;
import com.dat_viet_group.notification_service.common.ErrorCode;
import com.dat_viet_group.notification_service.common.PageResponse;
import com.dat_viet_group.notification_service.config.JwtUserPrincipal;
import com.dat_viet_group.notification_service.dto.request.CreateNotificationRequest;
import com.dat_viet_group.notification_service.dto.request.UpdateNotificationRequest;
import com.dat_viet_group.notification_service.dto.response.NotificationResponse;
import com.dat_viet_group.notification_service.service.NotificationService;
import com.dat_viet_group.notification_service.service.impl.NotificationEmailService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/admin/notifications")
@RequiredArgsConstructor
public class AdminNotificationController {

    private final NotificationService notificationService;
    private final NotificationEmailService notificationEmailService;

    @PostMapping("/test-email")
    public ResponseEntity<ApiResponse<String>> testEmail(
            @RequestParam(required = false) String to,
            @AuthenticationPrincipal JwtUserPrincipal principal) {
        String target = StringUtils.hasText(to) ? to.trim() : (principal == null ? null : principal.username());
        if (!StringUtils.hasText(target) || !target.contains("@")) {
            return ApiResponse.error(ErrorCode.INVALID_INPUT_FORMAT, "Hãy truyền ?to=<email>");
        }
        try {
            String from = notificationEmailService.sendTest(target);
            return ApiResponse.ok("Đã gửi email thử tới " + target + " (người gửi: " + from + ")", target);
        } catch (Exception e) {
            log.error("Gửi email thử tới {} thất bại", target, e);
            Throwable root = e;
            while (root.getCause() != null) {
                root = root.getCause();
            }
            return ApiResponse.error(ErrorCode.UNCATEGORIZED_EXCEPTION,
                    "Gửi email thất bại: " + e.getMessage() + (root != e ? " | Nguyên nhân: " + root.getMessage() : ""));
        }
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<NotificationResponse>>> getAll(
            @RequestParam(required = false) Long typeId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.ok("Lấy danh sách thông báo thành công",
                notificationService.getAll(typeId, keyword, page, size));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<NotificationResponse>> getById(@PathVariable Long id) {
        return ApiResponse.ok("Lấy chi tiết thông báo thành công", notificationService.getById(id));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<NotificationResponse>> create(
            @Validated @RequestBody CreateNotificationRequest request,
            @AuthenticationPrincipal JwtUserPrincipal principal) {
        Long adminId = principal == null ? null : principal.userId();
        return ApiResponse.created("Tạo và gửi thông báo thành công", notificationService.create(request, adminId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<NotificationResponse>> update(
            @PathVariable Long id,
            @Validated @RequestBody UpdateNotificationRequest request) {
        return ApiResponse.ok("Cập nhật thông báo thành công", notificationService.update(id, request));
    }

    @PatchMapping("/{id}/toggle")
    public ResponseEntity<ApiResponse<NotificationResponse>> toggle(@PathVariable Long id) {
        return ApiResponse.ok("Đổi trạng thái ẩn/hiện thành công", notificationService.toggle(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        notificationService.delete(id);
        return ApiResponse.ok("Xóa thông báo thành công");
    }
}
