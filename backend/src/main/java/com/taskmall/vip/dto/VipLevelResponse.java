package com.taskmall.vip.dto;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * VIP 等级响应模型，展示等级价格、任务额度和当前用户是否持有。
 */
public record VipLevelResponse(
        Long id,
        Integer levelNo,
        String name,
        BigDecimal price,
        Integer dailyTaskLimit,
        BigDecimal commissionRate,
        Boolean enabled,
        Boolean current,
        Boolean purchasable,
        Instant createdAt
) {
}