package com.taskmall.wallet.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CreateWithdrawRequest(
        @NotNull @DecimalMin("0.00000001") BigDecimal amount,
        @NotBlank @Size(max = 32) String network,
        @NotBlank @Size(max = 192) String address,
        @NotBlank @Size(min = 6, max = 64) String fundPassword,
        @Size(max = 255) String remark
) {
}