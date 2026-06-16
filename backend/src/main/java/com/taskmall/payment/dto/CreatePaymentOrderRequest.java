package com.taskmall.payment.dto;

import com.taskmall.payment.PaymentOrderType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * 创建支付订单请求，后台用于预留自动回调或自动提现适配订单。
 */
public record CreatePaymentOrderRequest(
        @NotNull Long userId,
        @NotNull Long channelId,
        @NotNull PaymentOrderType orderType,
        @NotNull @DecimalMin("0.00000001") BigDecimal amount,
        String address,
        String txHash,
        String remark
) {
}