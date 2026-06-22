package com.wake.platform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "交付任务请求", description = "威客提交交付说明")
public record DeliverTaskRequest(@NotBlank @Size(max = 2000) String deliveryNote) {
}
