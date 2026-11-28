package com.dat_viet_group.notification_service.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class NotificationTypeRequest {

    @NotBlank(message = "Tên loại thông báo không được để trống")
    @Size(max = 100, message = "Tên tối đa 100 ký tự")
    private String name;

    private Boolean isActive;
}
