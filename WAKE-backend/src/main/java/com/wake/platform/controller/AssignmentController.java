package com.wake.platform.controller;

import com.wake.platform.common.ApiResponse;
import com.wake.platform.common.PageResponse;
import com.wake.platform.service.CurrentUserService;
import com.wake.platform.service.TaskService;
import com.wake.platform.vo.AssignmentVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/assignments")
@RequiredArgsConstructor
@Tag(name = "承接记录", description = "任务承接记录查询接口")
public class AssignmentController {

    private final TaskService taskService;
    private final CurrentUserService currentUserService;

    @GetMapping
    @Operation(summary = "分页查询承接记录")
    public ApiResponse<PageResponse<AssignmentVO>> search(@RequestParam(required = false) Long taskId,
                                                          @RequestParam(required = false) Long freelancerId,
                                                          @RequestParam(defaultValue = "1") int pageNum,
                                                          @RequestParam(defaultValue = "10") int pageSize) {
        return ApiResponse.ok(taskService.searchAssignments(taskId, freelancerId, pageNum, pageSize));
    }

    @GetMapping("/mine")
    @Operation(summary = "分页查询当前用户的承接记录")
    public ApiResponse<PageResponse<AssignmentVO>> mine(@RequestParam(defaultValue = "1") int pageNum,
                                                       @RequestParam(defaultValue = "10") int pageSize) {
        return ApiResponse.ok(taskService.searchAssignments(null, currentUserService.currentUserId(), pageNum, pageSize));
    }
}
