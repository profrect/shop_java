package com.taskmall.securityaccount;

/**
 * 密码找回申请状态。待审核只保存新密码哈希，审核通过后才真正替换登录密码。
 */
public enum PasswordResetStatus {
    PENDING,
    APPROVED,
    REJECTED
}