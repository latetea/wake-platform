package com.wake.platform.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "发送重置验证码请求", description = "找回密码时提交的邮箱")
public record PasswordResetCodeRequest(@NotBlank @Email String email) {
}
