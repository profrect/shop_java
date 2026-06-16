package com.taskmall.wallet.dto;

import jakarta.validation.constraints.Size;

public record ReviewWalletOrderRequest(
        @Size(max = 255) String remark
) {
}