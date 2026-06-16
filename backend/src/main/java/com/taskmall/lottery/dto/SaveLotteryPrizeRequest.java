package com.taskmall.lottery.dto;

import com.taskmall.lottery.LotteryPrizeType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * 后台保存抽奖奖品的请求体，配置奖品类型、金额、权重、库存和启停状态。
 */
public record SaveLotteryPrizeRequest(
        @NotBlank @Size(max = 128) String name,
        @Size(max = 500) String description,
        @NotNull LotteryPrizeType prizeType,
        @NotNull @DecimalMin("0.00000000") BigDecimal amount,
        @NotNull @Min(1) Integer weight,
        @NotNull @Min(0) Integer stock,
        @NotNull Boolean enabled
) {
}