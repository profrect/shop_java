package com.taskmall.payment.dto;

import com.taskmall.payment.PaymentOrderStatus;
import jakarta.validation.constraints.NotNull;

/**
 * 更新支付订单状态请求，后台只维护适配边界状态，不直接改变用户钱包。
 */
public record UpdatePaymentOrderStatusRequest(
        @NotNull PaymentOrderStatus status,
        String adapterStatus,
        String txHash,
        String callbackPayload,
        String remark
) {
}