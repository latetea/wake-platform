package com.wake.platform.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "重置密码请求", description = "通过邮箱验证码重置密码")
public record PasswordResetRequest(
        @Schema(description = "邮箱", example = "user01@test.com")
        @NotBlank @Email String email,
        @Schema(description = "验证码", example = "123456")
        @NotBlank String code,
        @Schema(description = "新密码", example = "654321")
        @NotBlank @Size(min = 6, max = 100) String newPassword
) {
}
