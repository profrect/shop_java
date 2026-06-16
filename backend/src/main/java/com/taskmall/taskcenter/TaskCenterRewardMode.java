package com.taskmall.taskcenter;

/**
 * 任务中心收益模式。固定收益直接快照配置金额，VIP 加成会在领取时叠加当前会员权益。
 */
public enum TaskCenterRewardMode {
    FIXED,
    VIP_BONUS
}