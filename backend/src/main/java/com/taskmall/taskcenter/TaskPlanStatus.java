package com.taskmall.taskcenter;

/**
 * 任务计划启停状态，停用计划不会再自动拉入用户，历史计划记录继续保留。
 */
public enum TaskPlanStatus {
    ENABLED,
    DISABLED
}