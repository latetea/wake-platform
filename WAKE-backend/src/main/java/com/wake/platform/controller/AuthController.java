package com.wake.platform.controller;

import com.wake.platform.common.ApiResponse;
import com.wake.platform.dto.ChangePasswordRequest;
import com.wake.platform.dto.LoginRequest;
import com.wake.platform.dto.PasswordResetCodeRequest;
import com.wake.platform.dto.PasswordResetRequest;
import com.wake.platform.dto.RegisterRequest;
import com.wake.platform.dto.UserUpdateRequest;
import com.wake.platform.service.AuthService;
import com.wake.platform.vo.LoginVO;
import com.wake.platform.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "认证与用户", description = "注册、登录、个人信息、密码管理接口")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @Operation(summary = "用户注册")
    public ApiResponse<UserVO> register(@Valid @RequestBody RegisterRequest request) {
        return ApiResponse.ok(authService.register(request));
    }

    @PostMapping("/login")
    @Operation(summary = "用户登录")
    public ApiResponse<LoginVO> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.ok(authService.login(request));
    }

    @PostMapping("/logout")
    @Operation(summary = "退出登录")
    public ApiResponse<Void> logout() {
        authService.logout();
        return ApiResponse.ok();
    }

    @GetMapping("/me")
    @Operation(summary = "获取当前登录用户信息")
    public ApiResponse<UserVO> me() {
        return ApiResponse.ok(authService.me());
    }

    @PutMapping("/me")
    @Operation(summary = "修改当前用户资料")
    public ApiResponse<UserVO> updateMe(@Valid @RequestBody UserUpdateRequest request) {
        return ApiResponse.ok(authService.updateMe(request));
    }

    @PutMapping("/password")
    @Operation(summary = "修改登录密码")
    public ApiResponse<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        authService.changePassword(request);
        return ApiResponse.ok();
    }

    @PostMapping("/password-reset/code")
    @Operation(summary = "发送找回密码验证码")
    public ApiResponse<Void> sendPasswordResetCode(@Valid @RequestBody PasswordResetCodeRequest request) {
        authService.sendPasswordResetCode(request);
        return ApiResponse.ok();
    }

    @PostMapping("/password-reset")
    @Operation(summary = "通过验证码重置密码")
    public ApiResponse<Void> resetPassword(@Valid @RequestBody PasswordResetRequest request) {
        authService.resetPassword(request);
        return ApiResponse.ok();
    }
}
