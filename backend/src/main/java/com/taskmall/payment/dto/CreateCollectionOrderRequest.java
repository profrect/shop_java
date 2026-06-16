package com.taskmall.payment.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * 创建归集订单请求，后台发起归集只保存订单框架，不执行真实链上转账。
 */
public record CreateCollectionOrderRequest(
        @NotNull Long channelId,
        @NotBlank String sourceAddress,
        String targetAddress,
        @NotNull @DecimalMin("0.00000001") BigDecimal amount,
        String remark
) {
}