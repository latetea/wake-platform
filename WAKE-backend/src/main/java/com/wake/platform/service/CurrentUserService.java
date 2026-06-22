package com.wake.platform.service;

import cn.dev33.satoken.stp.StpUtil;
import com.wake.platform.common.BizException;
import com.wake.platform.entity.User;
import com.wake.platform.enums.UserRole;
import com.wake.platform.enums.UserStatus;
import com.wake.platform.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CurrentUserService {

    private final UserMapper userMapper;

    public Long currentUserId() {
        return StpUtil.getLoginIdAsLong();
    }

    public User currentUser() {
        User user = userMapper.selectOneById(currentUserId());
        if (user == null) {
            throw BizException.unauthorized("登录用户不存在");
        }
        if (user.getStatus() != UserStatus.ENABLED) {
            throw BizException.forbidden("用户已被禁用");
        }
        return user;
    }

    public void requireRole(UserRole role) {
        User user = currentUser();
        if (user.getRole() != role) {
            throw BizException.forbidden("角色权限不足");
        }
    }
}
