package com.wake.platform.dto;

import com.wake.platform.enums.UserRole;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(name = "注册请求", description = "用户注册时提交的信息")
public record RegisterRequest(
        @Schema(description = "用户名", example = "user01")
        @NotBlank @Size(min = 3, max = 50) String username,
        @Schema(description = "密码", example = "123456")
        @NotBlank @Size(min = 6, max = 100) String password,
        @Schema(description = "邮箱", example = "user01@test.com")
        @NotBlank @Email String email,
        @Schema(description = "手机号", example = "13800000000")
        @Pattern(regexp = "^$|^1[3-9]\\d{9}$", message = "手机号格式不正确") String phone,
        @Schema(description = "用户角色", example = "EMPLOYER")
        @NotNull UserRole role
) {
}
