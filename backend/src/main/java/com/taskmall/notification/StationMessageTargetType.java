package com.taskmall.notification;

/**
 * 站内信发送范围，区分全站广播和单个会员定向消息。
 */
public enum StationMessageTargetType {
    /**
     * 全站广播消息，所有会员都可以在收件箱中看到。
     */
    ALL,
    /**
     * 单个会员定向消息，只允许指定用户读取。
     */
    USER,
    /**
     * VIP 等级消息，只允许指定 VIP 等级及以上会员读取。
     */
    VIP,
    /**
     * 角色消息，只允许指定系统角色读取，主要用于管理员或会员分层通知。
     */
    ROLE
}