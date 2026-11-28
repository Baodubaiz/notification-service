package com.dat_viet_group.notification_service.dto.request;

import java.util.List;

import com.dat_viet_group.notification_service.enums.TargetType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class CreateNotificationRequest {

    @NotNull(message = "Loại thông báo không được để trống")
    private Long notificationTypeId;

    @NotBlank(message = "Tiêu đề không được để trống")
    @Size(max = 255, message = "Tiêu đề tối đa 255 ký tự")
    private String title;

    @NotBlank(message = "Nội dung không được để trống")
    private String content;

    @Size(max = 500, message = "Đường dẫn ảnh tối đa 500 ký tự")
    private String image;

    private TargetType targetType;

    private Long targetId;

    @Size(max = 500, message = "Đường dẫn hành động tối đa 500 ký tự")
    private String actionUrl;

    // Ở microservice độc lập, truyền danh sách userIds nhận thông báo (broadcast toàn hệ thống sẽ đi qua Bước 4 từ BE chính)
    @NotEmpty(message = "Danh sách người nhận không được để trống")
    private List<Long> userIds;

    private boolean sendEmail;
}
