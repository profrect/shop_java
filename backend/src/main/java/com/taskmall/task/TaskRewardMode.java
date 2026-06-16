package com.taskmall.task;

/**
 * 任务收益结算模式，决定后台配置的基础收益在领取时如何换算成最终到账金额。
 */
public enum TaskRewardMode {
    /**
     * 固定收益模式，用户领取时直接快照任务基础收益，适合普通标准任务。
     */
    FIXED,
    /**
     * VIP 加成模式，用户领取时按基础收益叠加当前 VIP 收益系数，适合高等级权益任务。
     */
    VIP_BONUS
}