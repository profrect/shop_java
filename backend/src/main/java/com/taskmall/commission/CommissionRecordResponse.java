package com.taskmall.commission;

import java.math.BigDecimal;
import java.time.Instant;

public record CommissionRecordResponse(
        Long id,
        Long sourceUserId,
        String sourceBizNo,
        BigDecimal baseAmount,
        BigDecimal rate,
        BigDecimal amount,
        String status,
        Instant createdAt
) {
    /**
     * 将返佣记录转换为前台展示模型，保留结算时的基数、比例和到账金额。
     */
    public static CommissionRecordResponse from(CommissionRecord record) {
        return new CommissionRecordResponse(
                record.getId(),
                record.getSourceUserId(),
                record.getSourceBizNo(),
                record.getBaseAmount(),
                record.getRate(),
                record.getAmount(),
                record.getStatus().name(),
                record.getCreatedAt()
        );
    }
}