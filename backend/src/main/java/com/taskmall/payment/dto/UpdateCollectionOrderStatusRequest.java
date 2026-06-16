package com.taskmall.payment.dto;

import com.taskmall.payment.PaymentOrderStatus;
import jakarta.validation.constraints.NotNull;

/**
 * 更新归集订单状态请求，后台记录人工或适配器处理结果，不影响用户账务。
 */
public record UpdateCollectionOrderStatusRequest(
        @NotNull PaymentOrderStatus status,
        String adapterStatus,
        String txHash,
        String remark
) {
}