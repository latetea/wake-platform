package com.wake.platform.vo;

import com.wake.platform.entity.User;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "用户简要信息", description = "关联用户的简要资料")
public record UserSummaryVO(Long id, String username, String email, String phone) {
    public static UserSummaryVO from(User user) {
        if (user == null) {
            return null;
        }
        return new UserSummaryVO(user.getId(), user.getUsername(), user.getEmail(), user.getPhone());
    }
}
