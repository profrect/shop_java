package com.taskmall.taskcenter;

/**
 * 用户任务计划记录状态，ACTIVE 表示仍有任务待完成，COMPLETED 表示计划内任务全部通过。
 */
public enum TaskPlanRecordStatus {
    ACTIVE,
    COMPLETED,
    CANCELLED
}