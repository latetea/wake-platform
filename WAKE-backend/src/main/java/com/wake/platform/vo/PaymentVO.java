package com.wake.platform.vo;

import com.wake.platform.entity.PaymentRecord;
import com.wake.platform.enums.PaymentStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(name = "支付记录信息", description = "支付记录详情")
public record PaymentVO(Long id, Long taskId, Long employerId, Long freelancerId, String orderNo,
                        String alipayTradeNo, BigDecimal amount, PaymentStatus status,
                        LocalDateTime paidAt, LocalDateTime refundedAt) {
    public static PaymentVO from(PaymentRecord payment) {
        return new PaymentVO(payment.getId(), payment.getTaskId(), payment.getEmployerId(), payment.getFreelancerId(),
                payment.getOrderNo(), payment.getAlipayTradeNo(), payment.getAmount(), payment.getStatus(),
                payment.getPaidAt(), payment.getRefundedAt());
    }
}
