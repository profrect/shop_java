package com.taskmall.ranking;

/**
 * 排行榜类型，区分真实榜单和首页运营展示名单的业务位置。
 */
public enum RankingType {
    /**
     * 综合收益榜，真实数据来自收入类钱包流水，运营数据来自独立展示表。
     */
    EARNING,
    /**
     * 充值榜，真实数据来自已审核通过充值订单，运营数据只参与展示。
     */
    RECHARGE,
    /**
     * 任务收益榜，真实数据来自已结算任务记录，运营数据只参与展示。
     */
    TASK_REWARD,
    /**
     * 首页滚动收益名单，只作为运营展示，不进入资金账务。
     */
    HOME_EARNING_FEED
}