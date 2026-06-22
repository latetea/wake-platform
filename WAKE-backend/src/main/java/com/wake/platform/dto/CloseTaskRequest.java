package com.wake.platform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "关闭任务请求", description = "关闭任务时填写的原因")
public record CloseTaskRequest(@NotBlank @Size(max = 500) String reason) {
}
