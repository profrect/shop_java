package com.taskmall.wallet.dto;

import java.math.BigDecimal;

public record WalletOverview(
        String currency,
        BigDecimal availableBalance,
        BigDecimal frozenBalance
) {
}