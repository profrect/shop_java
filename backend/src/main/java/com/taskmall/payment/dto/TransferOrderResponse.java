package com.taskmall.payment.dto;

import com.taskmall.payment.TransferOrder;
import com.taskmall.payment.TransferOrderStatus;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * 站内转账响应，展示转出、转入、金额和完成状态。
 */
public record TransferOrderResponse(
        Long id,
        String orderNo,
        Long fromUserId,
        Long toUserId,
        BigDecimal amount,
        String currency,
        TransferOrderStatus status,
        String remark,
        Instant createdAt,
        Instant updatedAt
) {
    /**
     * 从转账订单实体转换为前后台响应对象。
     */
    public static TransferOrderResponse from(TransferOrder order) {
        return new TransferOrderResponse(
                order.getId(),
                order.getOrderNo(),
                order.getFromUserId(),
                order.getToUserId(),
                order.getAmount(),
                order.getCurrency(),
                order.getStatus(),
                order.getRemark(),
                order.getCreatedAt(),
                order.getUpdatedAt()
        );
    }
}