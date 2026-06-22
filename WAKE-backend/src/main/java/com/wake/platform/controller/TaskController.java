package com.wake.platform.controller;

import com.wake.platform.common.ApiResponse;
import com.wake.platform.common.PageResponse;
import com.wake.platform.dto.CloseTaskRequest;
import com.wake.platform.dto.DeliverTaskRequest;
import com.wake.platform.dto.RejectDeliveryRequest;
import com.wake.platform.dto.TaskCreateRequest;
import com.wake.platform.dto.TaskQueryRequest;
import com.wake.platform.dto.TaskUpdateRequest;
import com.wake.platform.service.CurrentUserService;
import com.wake.platform.service.TaskService;
import com.wake.platform.vo.AssignmentVO;
import com.wake.platform.vo.TaskVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
@Tag(name = "任务管理", description = "任务发布、查询、承接、交付、关闭等接口")
public class TaskController {

    private final TaskService taskService;
    private final CurrentUserService currentUserService;

    @PostMapping
    @Operation(summary = "创建任务")
    public ApiResponse<TaskVO> create(@Valid @RequestBody TaskCreateRequest request) {
        return ApiResponse.ok(taskService.create(request));
    }

    @GetMapping
    @Operation(summary = "分页查询任务大厅")
    public ApiResponse<PageResponse<TaskVO>> search(TaskQueryRequest request) {
        return ApiResponse.ok(taskService.search(request, null, null));
    }

    @GetMapping("/mine/employer")
    @Operation(summary = "分页查询当前雇主的任务")
    public ApiResponse<PageResponse<TaskVO>> myEmployerTasks(TaskQueryRequest request) {
        return ApiResponse.ok(taskService.search(request, currentUserService.currentUserId(), null));
    }

    @GetMapping("/mine/freelancer")
    @Operation(summary = "分页查询当前威客参与的任务")
    public ApiResponse<PageResponse<TaskVO>> myFreelancerTasks(TaskQueryRequest request) {
        return ApiResponse.ok(taskService.search(request, null, currentUserService.currentUserId()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取任务详情")
    public ApiResponse<TaskVO> detail(@PathVariable Long id) {
        return ApiResponse.ok(taskService.detail(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "修改任务")
    public ApiResponse<TaskVO> update(@PathVariable Long id, @Valid @RequestBody TaskUpdateRequest request) {
        return ApiResponse.ok(taskService.update(id, request));
    }

    @PostMapping("/{id}/close")
    @Operation(summary = "关闭任务")
    public ApiResponse<TaskVO> close(@PathVariable Long id, @Valid @RequestBody CloseTaskRequest request) {
        return ApiResponse.ok(taskService.close(id, request));
    }

    @PostMapping("/{id}/accept")
    @Operation(summary = "承接任务")
    public ApiResponse<AssignmentVO> accept(@PathVariable Long id) {
        return ApiResponse.ok(taskService.accept(id));
    }

    @PostMapping("/{id}/deliver")
    @Operation(summary = "提交任务交付")
    public ApiResponse<AssignmentVO> deliver(@PathVariable Long id, @Valid @RequestBody DeliverTaskRequest request) {
        return ApiResponse.ok(taskService.deliver(id, request));
    }

    @PostMapping("/{id}/confirm-delivery")
    @Operation(summary = "确认任务交付")
    public ApiResponse<AssignmentVO> confirmDelivery(@PathVariable Long id) {
        return ApiResponse.ok(taskService.confirmDelivery(id));
    }

    @PostMapping("/{id}/reject-delivery")
    @Operation(summary = "驳回任务交付")
    public ApiResponse<AssignmentVO> rejectDelivery(@PathVariable Long id,
                                                    @Valid @RequestBody RejectDeliveryRequest request) {
        return ApiResponse.ok(taskService.rejectDelivery(id, request));
    }
}
