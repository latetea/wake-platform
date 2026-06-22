package com.wake.platform.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "创建评价请求", description = "任务评价提交内容")
public record ReviewCreateRequest(
        @Schema(description = "任务 ID", example = "1")
        @NotNull Long taskId,
        @Schema(description = "评价内容", example = "沟通顺畅，交付及时")
        @NotBlank @Size(max = 2000) String content,
        @Schema(description = "评分，1 到 5 分", example = "5")
        @NotNull @Min(1) @Max(5) Integer score
) {
}
