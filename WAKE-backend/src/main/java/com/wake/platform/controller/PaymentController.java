package com.wake.platform.controller;

import com.wake.platform.common.ApiResponse;
import com.wake.platform.common.PageResponse;
import com.wake.platform.dto.PaymentQueryRequest;
import com.wake.platform.service.PaymentService;
import com.wake.platform.vo.PaymentCreateVO;
import com.wake.platform.vo.PaymentVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@Tag(name = "支付管理", description = "支付宝支付、查询、同步、退款接口")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/tasks/{taskId}")
    @Operation(summary = "为任务创建支付单")
    public ApiResponse<PaymentCreateVO> create(@PathVariable Long taskId) {
        return ApiResponse.ok(paymentService.createPayment(taskId));
    }

    @GetMapping
    @Operation(summary = "分页查询支付记录")
    public ApiResponse<PageResponse<PaymentVO>> search(PaymentQueryRequest request) {
        return ApiResponse.ok(paymentService.search(request));
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取支付记录详情")
    public ApiResponse<PaymentVO> detail(@PathVariable Long id) {
        return ApiResponse.ok(paymentService.detail(id));
    }

    @PostMapping("/{id}/sync")
    @Operation(summary = "主动同步支付状态")
    public ApiResponse<PaymentVO> sync(@PathVariable Long id) {
        return ApiResponse.ok(paymentService.syncQuery(id));
    }

    @PostMapping("/{id}/refund")
    @Operation(summary = "发起退款")
    public ApiResponse<PaymentVO> refund(@PathVariable Long id,
                                         @RequestParam(defaultValue = "任务支付退款") String reason) {
        return ApiResponse.ok(paymentService.refund(id, reason));
    }

    @PostMapping("/alipay/notify")
    @Operation(summary = "支付宝异步通知回调")
    public String alipayNotify(@RequestParam Map<String, String> params) {
        return paymentService.handleAlipayNotify(params);
    }
}
