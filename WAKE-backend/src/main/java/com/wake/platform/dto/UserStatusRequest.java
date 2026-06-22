package com.wake.platform.dto;

import com.wake.platform.enums.UserStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema(name = "修改用户状态请求", description = "管理员修改用户启用状态")
public record UserStatusRequest(@NotNull UserStatus status) {
}
