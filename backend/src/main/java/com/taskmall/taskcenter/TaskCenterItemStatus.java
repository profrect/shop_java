package com.taskmall.taskcenter;

/**
 * 任务中心商品化任务启停状态，停用后只影响后续展示和领取，不影响历史记录审核。
 */
public enum TaskCenterItemStatus {
    ENABLED,
    DISABLED
}