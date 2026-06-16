package com.taskmall.payment.dto;

import com.taskmall.payment.PaymentOrder;
import com.taskmall.payment.PaymentOrderStatus;
import com.taskmall.payment.PaymentOrderType;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * 支付订单响应，用于展示自动回调和自动提现适配边界状态。
 */
public record PaymentOrderResponse(
        Long id,
        String orderNo,
        Long userId,
        Long channelId,
        PaymentOrderType orderType,
        BigDecimal amount,
        String currency,
        String network,
        String address,
        String txHash,
        PaymentOrderStatus status,
        String adapterStatus,
        String callbackPayload,
        String remark,
        Instant reviewedAt,
        Instant createdAt,
        Instant updatedAt
) {
    /**
     * 从支付订单实体转换为响应对象，所有外部回调内容只作为数据展示。
     */
    public static PaymentOrderResponse from(PaymentOrder order) {
        return new PaymentOrderResponse(
                order.getId(),
                order.getOrderNo(),
                order.getUserId(),
                order.getChannelId(),
                order.getOrderType(),
                order.getAmount(),
                order.getCurrency(),
                order.getNetwork(),
                order.getAddress(),
                order.getTxHash(),
                order.getStatus(),
                order.getAdapterStatus(),
                order.getCallbackPayload(),
                order.getRemark(),
                order.getReviewedAt(),
                order.getCreatedAt(),
                order.getUpdatedAt()
        );
    }
}