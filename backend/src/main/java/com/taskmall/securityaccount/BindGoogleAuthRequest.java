package com.taskmall.securityaccount;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Google Auth 绑定请求。当前先保存可替换密钥边界，真实 TOTP 校验可在后续接入第三方策略。
 */
public record BindGoogleAuthRequest(
        @NotBlank @Size(max = 128) String secret,
        @Size(max = 32) String verificationCode
) {
}