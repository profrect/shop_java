package com.taskmall.securityaccount;

import jakarta.validation.constraints.Size;

/**
 * 后台审核密码找回请求。审核动作只允许从待审核进入通过或驳回，避免重复改密。
 */
public record ReviewPasswordResetRequest(
        @Size(max = 255) String remark
) {
}