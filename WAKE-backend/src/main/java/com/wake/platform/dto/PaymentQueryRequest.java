package com.wake.platform.dto;

import com.wake.platform.enums.PaymentStatus;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "支付记录查询参数", description = "支付记录列表查询条件")
public record PaymentQueryRequest(Long taskId, PaymentStatus status, Integer pageNum, Integer pageSize) {
    public int safePageNum() {
        return pageNum == null || pageNum < 1 ? 1 : pageNum;
    }

    public int safePageSize() {
        return pageSize == null || pageSize < 1 ? 10 : Math.min(pageSize, 100);
    }
}
