package com.taskmall.taskcenter;

/**
 * 任务计划拉入来源，区分后台人工分配和系统自动拉入，便于审计计划来源。
 */
public enum TaskPlanRecordSource {
    MANUAL,
    AUTO
}