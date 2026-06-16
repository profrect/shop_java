package com.taskmall.notification.dto;

import com.taskmall.notification.StationMessageTargetType;
import com.taskmall.user.UserRole;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 后台发送站内信请求体，支持全站广播和单个会员定向发送。
 */
public record SendStationMessageRequest(
        @NotNull StationMessageTargetType targetType,
        Long recipientUserId,
        @Min(0) Integer targetVipLevel,
        UserRole targetRole,
        @NotBlank @Size(max = 128) String title,
        @NotBlank @Size(max = 4000) String content
) {
}