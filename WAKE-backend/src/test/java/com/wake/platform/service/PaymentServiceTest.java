package com.wake.platform.service;

import com.alipay.api.response.AlipayTradeRefundResponse;
import com.alipay.api.response.AlipayTradeQueryResponse;
import com.wake.platform.common.BizException;
import com.wake.platform.entity.PaymentRecord;
import com.wake.platform.entity.Task;
import com.wake.platform.enums.PaymentStatus;
import com.wake.platform.enums.TaskStatus;
import com.wake.platform.enums.UserRole;
import com.wake.platform.mapper.PaymentRecordMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private PaymentRecordMapper paymentMapper;

    @Mock
    private TaskService taskService;

    @Mock
    private CurrentUserService currentUserService;

    @Mock
    private AlipayService alipayService;

    @InjectMocks
    private PaymentService paymentService;

    @Test
    void createPaymentBuildsPendingRecordForCompletedTask() {
        Task task = new Task();
        task.setId(20L);
        task.setEmployerId(100L);
        task.setFreelancerId(200L);
        task.setTitle("TEST_KEEP_COMPLETED");
        task.setBudget(new BigDecimal("88.00"));
        task.setStatus(TaskStatus.COMPLETED);
        when(taskService.requireTask(20L)).thenReturn(task);
        when(currentUserService.currentUserId()).thenReturn(100L);
        when(paymentMapper.findActiveByTaskId(20L)).thenReturn(null);
        when(alipayService.pagePay(any(), any(), any())).thenReturn("<form>ok</form>");

        var response = paymentService.createPayment(20L);

        verify(currentUserService).requireRole(UserRole.EMPLOYER);
        verify(paymentMapper).insert(any(PaymentRecord.class));
        assertThat(response.paymentForm()).contains("form");
        assertThat(response.payment().amount()).isEqualByComparingTo("88.00");
    }

    @Test
    void createPaymentRejectsDuplicatePendingPayment() {
        Task task = new Task();
        task.setId(20L);
        task.setEmployerId(100L);
        task.setStatus(TaskStatus.COMPLETED);
        when(taskService.requireTask(20L)).thenReturn(task);
        when(currentUserService.currentUserId()).thenReturn(100L);

        PaymentRecord payment = new PaymentRecord();
        payment.setStatus(PaymentStatus.PENDING);
        when(paymentMapper.findActiveByTaskId(20L)).thenReturn(payment);

        assertThatThrownBy(() -> paymentService.createPayment(20L))
                .isInstanceOf(BizException.class)
                .hasMessage("该任务已有进行中的支付单，请勿重复支付");

        verify(paymentMapper, never()).insert(any(PaymentRecord.class));
    }

    @Test
    void handleAlipayNotifyIsIdempotentForPaidRecord() {
        PaymentRecord payment = new PaymentRecord();
        payment.setOrderNo("TEST_KEEP_ORDER");
        payment.setStatus(PaymentStatus.PAID);
        when(alipayService.verifyNotify(any())).thenReturn(true);
        when(paymentMapper.findByOrderNo("TEST_KEEP_ORDER")).thenReturn(payment);

        String result = paymentService.handleAlipayNotify(Map.of(
                "out_trade_no", "TEST_KEEP_ORDER",
                "trade_status", "TRADE_SUCCESS"
        ));

        assertThat(result).isEqualTo("success");
    }

    @Test
    void handleAlipayNotifyMarksPendingRecordPaid() {
        PaymentRecord payment = new PaymentRecord();
        payment.setOrderNo("TEST_KEEP_ORDER");
        payment.setStatus(PaymentStatus.PENDING);
        when(alipayService.verifyNotify(any())).thenReturn(true);
        when(paymentMapper.findByOrderNo("TEST_KEEP_ORDER")).thenReturn(payment);

        String result = paymentService.handleAlipayNotify(Map.of(
                "out_trade_no", "TEST_KEEP_ORDER",
                "trade_status", "TRADE_SUCCESS",
                "trade_no", "ALIPAY123"
        ));

        assertThat(result).isEqualTo("success");
        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.PAID);
        assertThat(payment.getAlipayTradeNo()).isEqualTo("ALIPAY123");
        assertThat(payment.getCallbackPayload()).contains("TEST_KEEP_ORDER");
        verify(paymentMapper).update(payment);
    }

    @Test
    void syncQueryMarksPaymentPaidOnSuccessfulTrade() {
        PaymentRecord payment = new PaymentRecord();
        payment.setId(3L);
        payment.setOrderNo("TEST_KEEP_ORDER");
        payment.setStatus(PaymentStatus.PENDING);
        when(paymentMapper.selectOneById(3L)).thenReturn(payment);
        AlipayTradeQueryResponse response = mock(AlipayTradeQueryResponse.class);
        when(response.isSuccess()).thenReturn(true);
        when(response.getTradeStatus()).thenReturn("TRADE_SUCCESS");
        when(response.getTradeNo()).thenReturn("ALIPAY123");
        when(alipayService.query("TEST_KEEP_ORDER")).thenReturn(response);

        paymentService.syncQuery(3L);

        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.PAID);
        assertThat(payment.getAlipayTradeNo()).isEqualTo("ALIPAY123");
        verify(paymentMapper).update(payment);
    }

    @Test
    void refundRejectsNonPaidRecord() {
        PaymentRecord payment = new PaymentRecord();
        payment.setId(4L);
        payment.setStatus(PaymentStatus.PENDING);
        when(paymentMapper.selectOneById(4L)).thenReturn(payment);

        assertThatThrownBy(() -> paymentService.refund(4L, "refund"))
                .isInstanceOf(BizException.class)
                .hasMessage("只有已支付记录可以退款");
    }

    @Test
    void refundMarksRecordRefundedOnSuccess() {
        PaymentRecord payment = new PaymentRecord();
        payment.setId(5L);
        payment.setOrderNo("TEST_KEEP_ORDER");
        payment.setAmount(new BigDecimal("66.00"));
        payment.setStatus(PaymentStatus.PAID);
        when(paymentMapper.selectOneById(5L)).thenReturn(payment);
        AlipayTradeRefundResponse response = mock(AlipayTradeRefundResponse.class);
        when(response.isSuccess()).thenReturn(true);
        when(alipayService.refund("TEST_KEEP_ORDER", new BigDecimal("66.00"), "refund")).thenReturn(response);

        paymentService.refund(5L, "refund");

        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.REFUNDED);
        verify(paymentMapper, org.mockito.Mockito.times(2)).update(payment);
    }
}
