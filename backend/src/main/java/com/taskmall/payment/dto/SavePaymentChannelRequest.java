package com.taskmall.payment.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * 保存支付通道请求，后台只能维护公开通道参数和自动化开关，不接收任何私钥。
 */
public record SavePaymentChannelRequest(
        @NotBlank String channelCode,
        @NotBlank String name,
        @NotBlank String currency,
        @NotBlank String network,
        String depositAddress,
        String collectionAddress,
        @NotNull Boolean withdrawEnabled,
        @NotNull Boolean rechargeEnabled,
        @NotNull Boolean autoCallbackEnabled,
        @NotNull Boolean autoWithdrawEnabled,
        @NotNull @DecimalMin("0.00000000") BigDecimal minRechargeAmount,
        @NotNull @DecimalMin("0.00000000") BigDecimal minWithdrawAmount,
        @NotNull @DecimalMin("0.00000000") BigDecimal withdrawFee,
        @NotNull Integer sortOrder,
        @NotNull Boolean enabled,
        String remark
) {
}