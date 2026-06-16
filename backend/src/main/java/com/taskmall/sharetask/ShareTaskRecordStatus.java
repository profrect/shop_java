package com.taskmall.sharetask;

/**
 * 分享任务记录状态，控制用户从领取、提交到后台审核结算的生命周期。
 */
public enum ShareTaskRecordStatus {
    /**
     * 用户已领取分享任务，但尚未提交分享凭证。
     */
    CLAIMED,
    /**
     * 用户已提交分享凭证，等待后台审核。
     */
    SUBMITTED,
    /**
     * 后台审核通过，奖励已经按业务号入账。
     */
    APPROVED,
    /**
     * 后台审核驳回，不产生奖励入账。
     */
    REJECTED
}