package com.taskmall.securityaccount;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 设置或修改资金密码请求。首次设置不需要旧资金密码，后续修改必须校验旧资金密码。
 */
public record SetFundPasswordRequest(
        @Size(min = 6, max = 64) String oldFundPassword,
        @NotBlank @Size(min = 6, max = 64) String newFundPassword
) {
}