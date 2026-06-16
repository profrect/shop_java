package com.taskmall.lottery;

/**
 * 抽奖奖品类型，决定中奖后是否触发钱包入账。
 */
public enum LotteryPrizeType {
    /**
     * 余额类奖品，中奖后直接进入用户可用余额并写钱包流水。
     */
    BALANCE,
    /**
     * 非资金类奖品，只记录中奖结果，不改变钱包余额。
     */
    VIRTUAL,
    /**
     * 未中奖占位奖品，只记录抽奖结果。
     */
    NONE
}