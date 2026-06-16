package com.taskmall.sharetask;

/**
 * 分享任务启停状态，后台通过它控制任务是否在前台开放领取。
 */
public enum ShareTaskStatus {
    /**
     * 任务启用，符合条件的用户可以领取并提交分享凭证。
     */
    ENABLED,
    /**
     * 任务停用，前台不再展示，历史记录仍保留用于审计。
     */
    DISABLED
}