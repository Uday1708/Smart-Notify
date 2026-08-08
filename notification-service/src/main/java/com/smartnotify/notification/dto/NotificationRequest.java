package com.smartnotify.notification.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class NotificationRequest {
    @NotBlank(message = "userId is required")
    private String userId;

    @NotBlank(message = "type is required")
    private String type;

    @NotEmpty(message = "channels list cannot be empty")
    private List<String> channels;

    private Map<String, Object> templateData;
}
