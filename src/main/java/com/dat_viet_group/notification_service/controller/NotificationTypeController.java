package com.dat_viet_group.notification_service.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dat_viet_group.notification_service.common.ApiResponse;
import com.dat_viet_group.notification_service.dto.response.NotificationTypeResponse;
import com.dat_viet_group.notification_service.service.NotificationTypeService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/notification-types")
@RequiredArgsConstructor
public class NotificationTypeController {

    private final NotificationTypeService notificationTypeService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<NotificationTypeResponse>>> getActiveTypes() {
        return ApiResponse.ok("Lấy danh sách loại thông báo thành công", notificationTypeService.getActiveTypes());
    }
}
