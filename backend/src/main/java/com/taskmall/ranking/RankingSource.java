package com.taskmall.ranking;

/**
 * 榜单数据来源，前台可混排展示，后台必须能识别真实数据和运营展示数据。
 */
public enum RankingSource {
    /**
     * 来自钱包、充值和任务等真实业务表的只读统计数据。
     */
    REAL,
    /**
     * 来自运营维护表的展示数据，不参与任何资金或任务结算。
     */
    OPERATION
}