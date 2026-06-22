package com.wake.platform.dto;

import com.wake.platform.enums.TaskStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(name = "任务查询参数", description = "任务列表查询条件")
public record TaskQueryRequest(
        @Schema(description = "任务标题关键字")
        String title,
        @Schema(description = "任务状态")
        TaskStatus status,
        @Schema(description = "发布日期开始日期", example = "2026-06-01")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
        @Schema(description = "发布日期结束日期", example = "2026-06-30")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
        @Schema(description = "最小预算", example = "100.00")
        BigDecimal minBudget,
        @Schema(description = "最大预算", example = "1000.00")
        BigDecimal maxBudget,
        @Schema(description = "页码", example = "1")
        Integer pageNum,
        @Schema(description = "每页数量", example = "10")
        Integer pageSize
) {
    public int safePageNum() {
        return pageNum == null || pageNum < 1 ? 1 : pageNum;
    }

    public int safePageSize() {
        return pageSize == null || pageSize < 1 ? 10 : Math.min(pageSize, 100);
    }
}
