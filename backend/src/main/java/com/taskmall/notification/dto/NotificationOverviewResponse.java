package com.taskmall.notification.dto;

/**
 * 用户侧通知概览，前台轮询用它展示未读消息和可见弹窗数量。
 */
public record NotificationOverviewResponse(
        long unreadMessageCount,
        int activePopupCount
) {
}