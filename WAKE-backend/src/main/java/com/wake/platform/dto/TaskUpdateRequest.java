package com.wake.platform.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(name = "修改任务请求", description = "雇主修改任务时提交的信息")
public record TaskUpdateRequest(
        @Schema(description = "任务标题", example = "Logo 设计升级版")
        @Size(max = 120) String title,
        @Schema(description = "任务描述", example = "补充品牌规范后重新设计")
        @Size(max = 5000) String description,
        @Schema(description = "任务预算", example = "800.00")
        @DecimalMin("0.01") BigDecimal budget
) {
}
