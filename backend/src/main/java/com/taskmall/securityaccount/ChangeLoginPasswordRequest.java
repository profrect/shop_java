package com.taskmall.securityaccount;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 修改登录密码请求。必须同时提交旧密码和新密码，避免登录态被盗后无验证直接改密。
 */
public record ChangeLoginPasswordRequest(
        @NotBlank String oldPassword,
        @NotBlank @Size(min = 6, max = 64) String newPassword
) {
}