package com.wake.platform.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "修改用户资料请求", description = "当前登录用户修改个人资料")
public record UserUpdateRequest(
        @Schema(description = "用户名")
        @Size(min = 3, max = 50) String username,
        @Schema(description = "邮箱")
        @Email String email,
        @Schema(description = "手机号")
        @Pattern(regexp = "^$|^1[3-9]\\d{9}$", message = "手机号格式不正确") String phone
) {
}
