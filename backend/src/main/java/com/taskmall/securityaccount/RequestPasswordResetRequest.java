package com.taskmall.securityaccount;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 密码找回申请请求。无第三方凭据时走人工审核边界，审核通过后才替换登录密码。
 */
public record RequestPasswordResetRequest(
        @NotBlank @Size(min = 4, max = 64) String account,
        @NotBlank @Size(min = 6, max = 64) String newPassword,
        @NotBlank @Size(max = 128) String contact,
        @Size(max = 255) String remark
) {
}