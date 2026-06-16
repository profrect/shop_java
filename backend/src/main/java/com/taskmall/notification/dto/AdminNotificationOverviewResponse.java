package com.taskmall.notification.dto;

/**
 * 后台提醒响应模型，提醒数据实时来自待审订单状态，不落重复提醒表。
 */
public record AdminNotificationOverviewResponse(
        long pendingRechargeOrders,
        long pendingWithdrawOrders,
        long totalPendingOrders
) {
}