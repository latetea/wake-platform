package com.wake.platform.service;

import com.alipay.api.response.AlipayTradeQueryResponse;
import com.alipay.api.response.AlipayTradeRefundResponse;
import com.wake.platform.common.BizException;
import com.wake.platform.common.PageResponse;
import com.wake.platform.dto.PaymentQueryRequest;
import com.wake.platform.entity.PaymentRecord;
import com.wake.platform.entity.Task;
import com.wake.platform.enums.PaymentStatus;
import com.wake.platform.enums.TaskStatus;
import com.wake.platform.enums.UserRole;
import com.wake.platform.mapper.PaymentRecordMapper;
import com.wake.platform.vo.PaymentCreateVO;
import com.wake.platform.vo.PaymentVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRecordMapper paymentMapper;
    private final TaskService taskService;
    private final CurrentUserService currentUserService;
    private final AlipayService alipayService;

    @Transactional
    public PaymentCreateVO createPayment(Long taskId) {
        currentUserService.requireRole(UserRole.EMPLOYER);
        Task task = taskService.requireTask(taskId);
        if (!task.getEmployerId().equals(currentUserService.currentUserId())) {
            throw BizException.forbidden("只能支付自己的任务");
        }
        if (task.getStatus() != TaskStatus.COMPLETED) {
            throw BizException.badRequest("雇主确认交付后才能支付");
        }
        PaymentRecord activePayment = paymentMapper.findActiveByTaskId(taskId);
        if (activePayment != null) {
            if (activePayment.getStatus() == PaymentStatus.PAID) {
                throw BizException.badRequest("任务已支付");
            }
            throw BizException.badRequest("该任务已有进行中的支付单，请勿重复支付");
        }

        PaymentRecord payment = new PaymentRecord();
        payment.setTaskId(taskId);
        payment.setEmployerId(task.getEmployerId());
        payment.setFreelancerId(task.getFreelancerId());
        payment.setOrderNo("WAKE" + System.currentTimeMillis() + UUID.randomUUID().toString().replace("-", "").substring(0, 8));
        payment.setAmount(task.getBudget());
        payment.setStatus(PaymentStatus.PENDING);
        paymentMapper.insert(payment);

        String form = alipayService.pagePay(payment.getOrderNo(), task.getTitle(), task.getBudget());
        return new PaymentCreateVO(PaymentVO.from(payment), form);
    }

    @Transactional
    public String handleAlipayNotify(Map<String, String> params) {
        if (!alipayService.verifyNotify(params)) {
            return "failure";
        }
        String orderNo = params.get("out_trade_no");
        PaymentRecord payment = paymentMapper.findByOrderNo(orderNo);
        if (payment == null) {
            return "failure";
        }
        if (payment.getStatus() == PaymentStatus.PAID) {
            return "success";
        }
        String tradeStatus = params.get("trade_status");
        if ("TRADE_SUCCESS".equals(tradeStatus) || "TRADE_FINISHED".equals(tradeStatus)) {
            markPaymentPaid(payment, params.get("trade_no"), params.toString());
        }
        return "success";
    }

    @Transactional
    public PaymentVO syncQuery(Long paymentId) {
        PaymentRecord payment = requirePayment(paymentId);
        AlipayTradeQueryResponse response = alipayService.query(payment.getOrderNo());
        if (response.isSuccess() && ("TRADE_SUCCESS".equals(response.getTradeStatus())
                || "TRADE_FINISHED".equals(response.getTradeStatus()))) {
            markPaymentPaid(payment, response.getTradeNo(), null);
        }
        return PaymentVO.from(payment);
    }

    @Transactional
    public PaymentVO refund(Long paymentId, String reason) {
        PaymentRecord payment = requirePayment(paymentId);
        if (payment.getStatus() != PaymentStatus.PAID) {
            throw BizException.badRequest("只有已支付记录可以退款");
        }
        payment.setStatus(PaymentStatus.REFUND_PENDING);
        paymentMapper.update(payment);
        AlipayTradeRefundResponse response = alipayService.refund(payment.getOrderNo(), payment.getAmount(), reason);
        if (response.isSuccess()) {
            payment.setStatus(PaymentStatus.REFUNDED);
            payment.setRefundedAt(LocalDateTime.now());
        } else {
            payment.setStatus(PaymentStatus.FAILED);
        }
        paymentMapper.update(payment);
        return PaymentVO.from(payment);
    }

    public PaymentVO detail(Long id) {
        return PaymentVO.from(requirePayment(id));
    }

    public PageResponse<PaymentVO> search(PaymentQueryRequest request) {
        int pageNum = request.safePageNum();
        int pageSize = request.safePageSize();
        long offset = (long) (pageNum - 1) * pageSize;
        return new PageResponse<>(
                paymentMapper.search(request.taskId(), request.status(), pageSize, offset).stream().map(PaymentVO::from).toList(),
                paymentMapper.countSearch(request.taskId(), request.status()),
                pageNum,
                pageSize
        );
    }

    private PaymentRecord requirePayment(Long id) {
        PaymentRecord payment = paymentMapper.selectOneById(id);
        if (payment == null) {
            throw BizException.notFound("支付记录不存在");
        }
        return payment;
    }

    private void markPaymentPaid(PaymentRecord payment, String tradeNo, String callbackPayload) {
        payment.setStatus(PaymentStatus.PAID);
        payment.setAlipayTradeNo(tradeNo);
        payment.setPaidAt(LocalDateTime.now());
        if (callbackPayload != null) {
            payment.setCallbackPayload(callbackPayload);
        }
        paymentMapper.update(payment);
    }
}
