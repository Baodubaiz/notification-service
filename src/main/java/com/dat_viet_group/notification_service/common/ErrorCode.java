package com.dat_viet_group.notification_service.common;

import org.springframework.http.HttpStatus;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {
    UNCATEGORIZED_EXCEPTION(HttpStatus.INTERNAL_SERVER_ERROR, "Lỗi hệ thống"),
    INVALID_INPUT_FORMAT(HttpStatus.BAD_REQUEST, "Dữ liệu đầu vào không hợp lệ"),
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "Chưa xác thực hoặc token không hợp lệ"),
    NOTIFICATION_NOT_FOUND(HttpStatus.NOT_FOUND, "Không tìm thấy thông báo"),
    NOTIFICATION_TYPE_NOT_FOUND(HttpStatus.NOT_FOUND, "Không tìm thấy loại thông báo"),
    NOTIFICATION_TYPE_IN_USE(HttpStatus.BAD_REQUEST, "Loại thông báo đang được sử dụng, chỉ có thể ẩn"),
    NOTIFICATION_NO_RECEIVER(HttpStatus.BAD_REQUEST, "Không có người nhận hợp lệ");

    private final HttpStatus status;
    private final String messageTemplate;
}
