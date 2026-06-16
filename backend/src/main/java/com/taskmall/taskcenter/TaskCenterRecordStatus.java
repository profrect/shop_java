package com.taskmall.taskcenter;

/**
 * 任务中心领取记录状态，奖励只允许在 APPROVED 终态时入账。
 */
public enum TaskCenterRecordStatus {
    CLAIMED,
    SUBMITTED,
    APPROVED,
    REJECTED
}