package com.wake.platform.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(name = "创建任务请求", description = "雇主创建任务时提交的信息")
public record TaskCreateRequest(
        @Schema(description = "任务标题", example = "Logo 设计")
        @NotBlank @Size(max = 120) String title,
        @Schema(description = "任务描述", example = "需要科技风 logo")
        @NotBlank @Size(max = 5000) String description,
        @Schema(description = "任务预算", example = "500.00")
        @NotNull @DecimalMin("0.01") BigDecimal budget
) {
}
