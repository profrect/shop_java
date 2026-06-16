package com.taskmall.ranking.dto;

import java.util.List;

/**
 * 前台排行榜聚合响应模型，首页和排行榜页共用同一份榜单口径。
 */
public record RankingOverviewResponse(
        List<RankingItemResponse> earningRanking,
        List<RankingItemResponse> rechargeRanking,
        List<RankingItemResponse> taskRewardRanking,
        List<RankingItemResponse> homeEarningFeed
) {
}