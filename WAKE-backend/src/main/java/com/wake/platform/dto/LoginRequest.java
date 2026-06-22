package com.wake.platform.dto;

import jakarta.validation.constraints.NotBlank;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "登录请求", description = "用户登录时提交的信息")
public record LoginRequest(@NotBlank String username, @NotBlank String password) {
}
