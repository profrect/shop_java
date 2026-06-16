package com.taskmall.payment.dto;

import com.taskmall.payment.PaymentChannel;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * 支付通道响应，前后台共用通道展示数据，但不返回任何外部密钥。
 */
public record PaymentChannelResponse(
        Long id,
        String channelCode,
        String name,
        String currency,
        String network,
        String depositAddress,
        String collectionAddress,
        Boolean withdrawEnabled,
        Boolean rechargeEnabled,
        Boolean autoCallbackEnabled,
        Boolean autoWithdrawEnabled,
        BigDecimal minRechargeAmount,
        BigDecimal minWithdrawAmount,
        BigDecimal withdrawFee,
        Integer sortOrder,
        Boolean enabled,
        String remark,
        Instant createdAt,
        Instant updatedAt
) {
    /**
     * 从通道实体转换为响应对象，避免控制器直接暴露实体结构。
     */
    public static PaymentChannelResponse from(PaymentChannel channel) {
        return new PaymentChannelResponse(
                channel.getId(),
                channel.getChannelCode(),
                channel.getName(),
                channel.getCurrency(),
                channel.getNetwork(),
                channel.getDepositAddress(),
                channel.getCollectionAddress(),
                channel.getWithdrawEnabled(),
                channel.getRechargeEnabled(),
                channel.getAutoCallbackEnabled(),
                channel.getAutoWithdrawEnabled(),
                channel.getMinRechargeAmount(),
                channel.getMinWithdrawAmount(),
                channel.getWithdrawFee(),
                channel.getSortOrder(),
                channel.getEnabled(),
                channel.getRemark(),
                channel.getCreatedAt(),
                channel.getUpdatedAt()
        );
    }
}