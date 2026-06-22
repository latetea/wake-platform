package com.wake.platform.vo;

import com.wake.platform.entity.User;
import com.wake.platform.enums.UserRole;
import com.wake.platform.enums.UserStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(name = "用户信息", description = "返回给前端的用户信息")
public record UserVO(Long id, String username, String email, String phone, UserRole role, UserStatus status,
                     LocalDateTime createdAt) {
    public static UserVO from(User user) {
        return new UserVO(user.getId(), user.getUsername(), user.getEmail(), user.getPhone(), user.getRole(),
                user.getStatus(), user.getCreatedAt());
    }
}
