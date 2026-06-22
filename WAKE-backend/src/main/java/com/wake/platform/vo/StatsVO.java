package com.wake.platform.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

@Schema(name = "平台统计信息", description = "管理后台统计数据")
public record StatsVO(long userCount, long employerCount, long freelancerCount, long taskCount,
                      long openTaskCount, long inProgressTaskCount, long completedTaskCount, long closedTaskCount,
                      BigDecimal paidAmount, long paidCount, long refundedCount) {
}
