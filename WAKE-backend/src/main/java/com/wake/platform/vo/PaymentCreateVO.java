package com.wake.platform.vo;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "创建支付单返回", description = "支付记录和支付宝表单内容")
public record PaymentCreateVO(PaymentVO payment, String paymentForm) {
}
