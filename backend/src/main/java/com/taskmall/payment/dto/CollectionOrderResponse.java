package com.taskmall.payment.dto;

import com.taskmall.payment.CollectionOrder;
import com.taskmall.payment.PaymentOrderStatus;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * 归集订单响应，用于后台审计归集来源、目标、金额和处理状态。
 */
public record CollectionOrderResponse(
        Long id,
        String orderNo,
        Long channelId,
        String sourceAddress,
        String targetAddress,
        BigDecimal amount,
        String currency,
        String network,
        String txHash,
        PaymentOrderStatus status,
        String adapterStatus,
        String remark,
        Long createdBy,
        Instant reviewedAt,
        Instant createdAt,
        Instant updatedAt
) {
    /**
     * 从归集订单实体转换为后台响应对象。
     */
    public static CollectionOrderResponse from(CollectionOrder order) {
        return new CollectionOrderResponse(
                order.getId(),
                order.getOrderNo(),
                order.getChannelId(),
                order.getSourceAddress(),
                order.getTargetAddress(),
                order.getAmount(),
                order.getCurrency(),
                order.getNetwork(),
                order.getTxHash(),
                order.getStatus(),
                order.getAdapterStatus(),
                order.getRemark(),
                order.getCreatedBy(),
                order.getReviewedAt(),
                order.getCreatedAt(),
                order.getUpdatedAt()
        );
    }
}