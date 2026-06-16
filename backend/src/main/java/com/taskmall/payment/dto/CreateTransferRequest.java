package com.taskmall.payment.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * 创建站内转账请求，转账必须带资金密码并由后端锁定双方钱包处理。
 */
public record CreateTransferRequest(
        @NotNull Long toUserId,
        @NotNull @DecimalMin("0.00000001") BigDecimal amount,
        @NotBlank String fundPassword,
        String remark
) {
}