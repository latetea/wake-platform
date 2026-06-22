package com.wake.platform.entity;

import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import com.wake.platform.enums.PaymentStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Table("payment_records")
public class PaymentRecord {
    @Id(keyType = KeyType.Auto)
    private Long id;
    private Long taskId;
    private Long employerId;
    private Long freelancerId;
    private String orderNo;
    private String alipayTradeNo;
    private BigDecimal amount;
    private PaymentStatus status;
    private LocalDateTime paidAt;
    private LocalDateTime refundedAt;
    private String callbackPayload;
    @Column(onInsertValue = "now()")
    private LocalDateTime createdAt;
    @Column(onInsertValue = "now()", onUpdateValue = "now()")
    private LocalDateTime updatedAt;
}
