package com.taskmall.wallet.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CreateRechargeRequest(
        @NotNull @DecimalMin("0.00000001") BigDecimal amount,
        @NotBlank @Size(max = 32) String network,
        @Size(max = 128) String txHash,
        @Size(max = 255) String remark
) {
}