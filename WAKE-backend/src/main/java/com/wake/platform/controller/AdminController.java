package com.wake.platform.controller;

import com.wake.platform.common.ApiResponse;
import com.wake.platform.common.PageResponse;
import com.wake.platform.dto.PaymentQueryRequest;
import com.wake.platform.dto.TaskQueryRequest;
import com.wake.platform.dto.UserStatusRequest;
import com.wake.platform.enums.UserRole;
import com.wake.platform.enums.UserStatus;
import com.wake.platform.service.CurrentUserService;
import com.wake.platform.service.PaymentService;
import com.wake.platform.service.ReviewService;
import com.wake.platform.service.StatsService;
import com.wake.platform.service.TaskService;
import com.wake.platform.service.UserService;
import com.wake.platform.vo.PaymentVO;
import com.wake.platform.vo.ReviewVO;
import com.wake.platform.vo.StatsVO;
import com.wake.platform.vo.TaskVO;
import com.wake.platform.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@Tag(name = "后台管理", description = "管理员端的用户、任务、评价、支付和统计接口")
public class AdminController {

    private final CurrentUserService currentUserService;
    private final UserService userService;
    private final TaskService taskService;
    private final ReviewService reviewService;
    private final PaymentService paymentService;
    private final StatsService statsService;

    @GetMapping("/users")
    @Operation(summary = "分页查询用户")
    public ApiResponse<PageResponse<UserVO>> users(@RequestParam(required = false) UserRole role,
                                                   @RequestParam(required = false) UserStatus status,
                                                   @RequestParam(required = false) String keyword,
                                                   @RequestParam(defaultValue = "1") int pageNum,
                                                   @RequestParam(defaultValue = "10") int pageSize) {
        requireAdmin();
        return ApiResponse.ok(userService.search(role, status, keyword, pageNum, pageSize));
    }

    @PutMapping("/users/{id}/status")
    @Operation(summary = "修改用户状态")
    public ApiResponse<UserVO> updateUserStatus(@PathVariable Long id, @Valid @RequestBody UserStatusRequest request) {
        requireAdmin();
        return ApiResponse.ok(userService.updateStatus(id, request));
    }

    @GetMapping("/tasks")
    @Operation(summary = "分页查询任务")
    public ApiResponse<PageResponse<TaskVO>> tasks(TaskQueryRequest request) {
        requireAdmin();
        return ApiResponse.ok(taskService.search(request, null, null));
    }

    @GetMapping("/reviews")
    @Operation(summary = "分页查询评价")
    public ApiResponse<PageResponse<ReviewVO>> reviews(@RequestParam(required = false) Long taskId,
                                                       @RequestParam(required = false) Long reviewerId,
                                                       @RequestParam(required = false) Long revieweeId,
                                                       @RequestParam(defaultValue = "1") int pageNum,
                                                       @RequestParam(defaultValue = "10") int pageSize) {
        requireAdmin();
        return ApiResponse.ok(reviewService.search(taskId, reviewerId, revieweeId, pageNum, pageSize));
    }

    @GetMapping("/payments")
    @Operation(summary = "分页查询支付记录")
    public ApiResponse<PageResponse<PaymentVO>> payments(PaymentQueryRequest request) {
        requireAdmin();
        return ApiResponse.ok(paymentService.search(request));
    }

    @GetMapping("/stats")
    @Operation(summary = "获取平台统计数据")
    public ApiResponse<StatsVO> stats() {
        requireAdmin();
        return ApiResponse.ok(statsService.platformStats());
    }

    private void requireAdmin() {
        currentUserService.requireRole(UserRole.ADMIN);
    }
}
