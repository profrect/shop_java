package com.taskmall.vip.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record SaveVipLevelRequest(
        @NotNull @Min(0) Integer levelNo,
        @NotBlank @Size(max = 64) String name,
        @NotNull @DecimalMin(value = "0.00000000") BigDecimal price,
        @NotNull @Min(0) Integer dailyTaskLimit,
        @NotNull @DecimalMin(value = "0.000000") BigDecimal commissionRate,
        @NotNull Boolean enabled
) {
    /**
     * 后台保存 VIP 等级时必须传入完整权益配置，避免局部更新造成价格、额度或返佣比例口径不一致。
     */
    public SaveVipLevelRequest {
    }
}