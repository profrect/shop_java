package com.taskmall.lottery.dto;

import java.util.List;

/**
 * 前台抽奖状态响应模型，包含抽奖配置、今日次数、奖池和最近抽奖记录。
 */
public record LotteryStatusResponse(
        LotteryConfigResponse config,
        Integer usedDrawsToday,
        Integer remainingDrawsToday,
        List<LotteryPrizeResponse> prizes,
        List<LotteryRecordResponse> recentRecords
) {
}