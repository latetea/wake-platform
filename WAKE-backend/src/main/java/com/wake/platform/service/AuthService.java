package com.wake.platform.service;

import cn.dev33.satoken.stp.StpUtil;
import com.wake.platform.common.BizException;
import com.wake.platform.dto.ChangePasswordRequest;
import com.wake.platform.dto.LoginRequest;
import com.wake.platform.dto.PasswordResetCodeRequest;
import com.wake.platform.dto.PasswordResetRequest;
import com.wake.platform.dto.RegisterRequest;
import com.wake.platform.dto.UserUpdateRequest;
import com.wake.platform.entity.User;
import com.wake.platform.enums.UserRole;
import com.wake.platform.enums.UserStatus;
import com.wake.platform.mapper.UserMapper;
import com.wake.platform.vo.LoginVO;
import com.wake.platform.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final CurrentUserService currentUserService;
    private final MailVerificationService mailVerificationService;

    @Transactional
    public UserVO register(RegisterRequest request) {
        if (request.role() == UserRole.ADMIN) {
            throw BizException.badRequest("管理员账号不能公开注册");
        }
        ensureUnique(null, request.username(), request.email(), request.phone());
        User user = new User();
        user.setUsername(request.username());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setEmail(request.email());
        user.setPhone(request.phone());
        user.setRole(request.role());
        user.setStatus(UserStatus.ENABLED);
        userMapper.insert(user);
        return UserVO.from(user);
    }

    public LoginVO login(LoginRequest request) {
        User user = userMapper.findByUsername(request.username());
        if (user == null || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw BizException.unauthorized("用户名或密码错误");
        }
        if (user.getStatus() != UserStatus.ENABLED) {
            throw BizException.forbidden("用户已被禁用");
        }
        StpUtil.login(user.getId());
        return new LoginVO(StpUtil.getTokenValue(), UserVO.from(user));
    }

    public void logout() {
        StpUtil.logout();
    }

    public UserVO me() {
        return UserVO.from(currentUserService.currentUser());
    }

    @Transactional
    public UserVO updateMe(UserUpdateRequest request) {
        User user = currentUserService.currentUser();
        ensureUnique(user.getId(), request.username(), request.email(), request.phone());
        if (StringUtils.hasText(request.username())) {
            user.setUsername(request.username());
        }
        if (StringUtils.hasText(request.email())) {
            user.setEmail(request.email());
        }
        if (request.phone() != null) {
            user.setPhone(request.phone());
        }
        userMapper.update(user);
        return UserVO.from(user);
    }

    @Transactional
    public void changePassword(ChangePasswordRequest request) {
        User user = currentUserService.currentUser();
        if (!passwordEncoder.matches(request.oldPassword(), user.getPasswordHash())) {
            throw BizException.badRequest("原密码错误");
        }
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userMapper.update(user);
    }

    public void sendPasswordResetCode(PasswordResetCodeRequest request) {
        User user = userMapper.findByEmail(request.email());
        if (user == null) {
            throw BizException.notFound("邮箱未注册");
        }
        mailVerificationService.sendPasswordResetCode(request.email());
    }

    @Transactional
    public void resetPassword(PasswordResetRequest request) {
        mailVerificationService.verify(request.email(), request.code());
        User user = userMapper.findByEmail(request.email());
        if (user == null) {
            throw BizException.notFound("邮箱未注册");
        }
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userMapper.update(user);
    }

    private void ensureUnique(Long selfId, String username, String email, String phone) {
        User usernameUser = StringUtils.hasText(username) ? userMapper.findByUsername(username) : null;
        if (usernameUser != null && !usernameUser.getId().equals(selfId)) {
            throw BizException.badRequest("用户名已存在");
        }
        User emailUser = StringUtils.hasText(email) ? userMapper.findByEmail(email) : null;
        if (emailUser != null && !emailUser.getId().equals(selfId)) {
            throw BizException.badRequest("邮箱已存在");
        }
        if (StringUtils.hasText(phone)) {
            // 手机号唯一性由数据库约束保证，这里不再增加一次查询。
        }
    }
}
