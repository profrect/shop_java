package com.taskmall.vip.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * 用户购买 VIP 等级的请求体。
 */
public record PurchaseVipRequest(
        @NotNull @Min(0) Integer levelNo
) {
}