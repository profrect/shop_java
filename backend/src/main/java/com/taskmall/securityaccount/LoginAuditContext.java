package com.taskmall.securityaccount;

/**
 * 登录日志上下文。认证入口把请求来源传入服务层，用于成功和失败登录都能落审计日志。
 */
public record LoginAuditContext(
        String ipAddress,
        String userAgent
) {
}