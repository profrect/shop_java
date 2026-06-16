package com.taskmall.checkin.dto;

import java.util.List;

/**
 * 前台签到状态响应模型，包含今日是否已签到、当前奖励配置和最近签到记录。
 */
public record CheckinStatusResponse(
        CheckinConfigResponse config,
        boolean checkedToday,
        CheckinRecordResponse todayRecord,
        List<CheckinRecordResponse> recentRecords
) {
}