package com.taskmall.notification.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;

/**
 * 后台保存公告弹窗请求体，弹窗只影响前台展示，不产生业务状态变更。
 */
public record SaveNotificationPopupRequest(
        @NotBlank @Size(max = 128) String title,
        @NotBlank @Size(max = 4000) String content,
        @NotNull @Min(0) Integer sortOrder,
        @NotNull Boolean enabled,
        Instant startAt,
        Instant endAt
) {
}