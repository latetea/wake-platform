package com.wake.platform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "修改密码请求", description = "已登录用户修改密码")
public record ChangePasswordRequest(
        @Schema(description = "原密码")
        @NotBlank String oldPassword,
        @Schema(description = "新密码")
        @NotBlank @Size(min = 6, max = 100) String newPassword
) {
}
