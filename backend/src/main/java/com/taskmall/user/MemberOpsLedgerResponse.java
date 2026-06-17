package com.taskmall.user;

import com.taskmall.wallet.WalletLedgerDirection;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * 会员运营账变展示项，来自真实钱包流水，只读展示资金变化证据。
 */
public record MemberOpsLedgerResponse(
        Long id,
        Long userId,
        String bizType,
        String bizNo,
        WalletLedgerDirection direction,
        BigDecimal amount,
        BigDecimal balanceAfter,
        String remark,
        Instant createdAt
) {
}