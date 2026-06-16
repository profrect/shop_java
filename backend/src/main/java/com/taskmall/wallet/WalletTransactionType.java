package com.taskmall.wallet;

/**
 * 钱包账变业务类型，标识每笔余额变化来自哪条业务链路。
 */
public enum WalletTransactionType {
    /**
     * 充值订单审核通过后增加可用余额。
     */
    RECHARGE_APPROVED,
    /**
     * 用户发起提现时从可用余额转入冻结余额。
     */
    WITHDRAW_FREEZE,
    /**
     * 提现审核通过后扣减冻结余额。
     */
    WITHDRAW_APPROVED,
    /**
     * 提现审核驳回后从冻结余额解冻回可用余额。
     */
    WITHDRAW_REJECTED,
    /**
     * 用户任务提交通过后获得任务收益。
     */
    TASK_REWARD,
    /**
     * 用户购买更高 VIP 等级时扣减可用余额。
     */
    VIP_UPGRADE,
    /**
     * 下级完成任务后，上级获得邀请返佣收益。
     */
    INVITE_COMMISSION,
    /**
     * 用户每日签到成功后获得签到奖励。
     */
    CHECKIN_REWARD,
    /**
     * 分享任务审核通过后获得分享任务奖励。
     */
    SHARE_TASK_REWARD,
    /**
     * 用户抽中余额类奖品后获得抽奖奖励。
     */
    LOTTERY_REWARD,
    /**
     * 任务中心记录审核通过后获得任务中心奖励。
     */
    TASK_CENTER_REWARD,
    /**
     * 站内转账转出，扣减转出用户可用余额。
     */
    TRANSFER_OUT,
    /**
     * 站内转账转入，增加转入用户可用余额。
     */
    TRANSFER_IN
}