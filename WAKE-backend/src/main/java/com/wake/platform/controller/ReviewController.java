package com.wake.platform.controller;

import com.wake.platform.common.ApiResponse;
import com.wake.platform.common.PageResponse;
import com.wake.platform.dto.ReviewCreateRequest;
import com.wake.platform.service.ReviewService;
import com.wake.platform.vo.ReviewVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
@Tag(name = "任务评价", description = "任务评价创建与查询接口")
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping
    @Operation(summary = "创建任务评价")
    public ApiResponse<ReviewVO> create(@Valid @RequestBody ReviewCreateRequest request) {
        return ApiResponse.ok(reviewService.create(request));
    }

    @GetMapping
    @Operation(summary = "分页查询任务评价")
    public ApiResponse<PageResponse<ReviewVO>> search(@RequestParam(required = false) Long taskId,
                                                      @RequestParam(required = false) Long reviewerId,
                                                      @RequestParam(required = false) Long revieweeId,
                                                      @RequestParam(defaultValue = "1") int pageNum,
                                                      @RequestParam(defaultValue = "10") int pageSize) {
        return ApiResponse.ok(reviewService.search(taskId, reviewerId, revieweeId, pageNum, pageSize));
    }
}
