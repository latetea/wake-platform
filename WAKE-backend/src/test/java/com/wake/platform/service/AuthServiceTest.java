package com.wake.platform.service;

import com.wake.platform.common.BizException;
import com.wake.platform.dto.LoginRequest;
import com.wake.platform.dto.PasswordResetCodeRequest;
import com.wake.platform.dto.RegisterRequest;
import com.wake.platform.dto.UserUpdateRequest;
import com.wake.platform.entity.User;
import com.wake.platform.enums.UserRole;
import com.wake.platform.enums.UserStatus;
import com.wake.platform.mapper.UserMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserMapper userMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private CurrentUserService currentUserService;

    @Mock
    private MailVerificationService mailVerificationService;

    @InjectMocks
    private AuthService authService;

    @Test
    void registerRejectsAdminRole() {
        RegisterRequest request = new RegisterRequest("adminCandidate", "secret123", "admin@test.local", "13800000000",
                UserRole.ADMIN);

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(BizException.class)
                .hasMessage("管理员账号不能公开注册");
    }

    @Test
    void loginRejectsDisabledUser() {
        User user = buildUser(1L, "tester", UserRole.EMPLOYER, UserStatus.DISABLED);
        user.setPasswordHash("encoded");
        when(userMapper.findByUsername("tester")).thenReturn(user);
        when(passwordEncoder.matches("secret123", "encoded")).thenReturn(true);

        assertThatThrownBy(() -> authService.login(new LoginRequest("tester", "secret123")))
                .isInstanceOf(BizException.class)
                .hasMessage("用户已被禁用");
    }

    @Test
    void updateMeOnlyChangesProvidedFields() {
        User user = buildUser(2L, "old-name", UserRole.FREELANCER, UserStatus.ENABLED);
        user.setEmail("old@test.local");
        user.setPhone("13800000001");
        when(currentUserService.currentUser()).thenReturn(user);
        when(userMapper.findByUsername("new-name")).thenReturn(null);
        when(userMapper.findByEmail("new@test.local")).thenReturn(null);

        authService.updateMe(new UserUpdateRequest("new-name", "new@test.local", null));

        assertThat(user.getUsername()).isEqualTo("new-name");
        assertThat(user.getEmail()).isEqualTo("new@test.local");
        assertThat(user.getPhone()).isEqualTo("13800000001");
        verify(userMapper).update(user);
    }

    @Test
    void sendPasswordResetCodeRejectsUnknownEmail() {
        when(userMapper.findByEmail("missing@test.local")).thenReturn(null);

        assertThatThrownBy(() -> authService.sendPasswordResetCode(new PasswordResetCodeRequest("missing@test.local")))
                .isInstanceOf(BizException.class)
                .hasMessage("邮箱未注册");
        verify(mailVerificationService, never()).sendPasswordResetCode(any());
    }

    private User buildUser(Long id, String username, UserRole role, UserStatus status) {
        User user = new User();
        user.setId(id);
        user.setUsername(username);
        user.setRole(role);
        user.setStatus(status);
        user.setEmail(username + "@test.local");
        return user;
    }
}
