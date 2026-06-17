package com.taskmall.user;

import jakarta.validation.constraints.Size;

/**
 * 后台单会员控制请求，集中维护会员状态、分组和业务准入开关。
 */
public record UpdateMemberControlsRequest(
        UserStatus status,
        @Size(max = 16) String languageCode,
        @Size(max = 64) String memberGroup,
        Boolean withdrawEnabled,
        Boolean taskEnabled,
        Boolean upgradeRebateEnabled,
        Boolean inviteEnabled,
        @Size(max = 255) String remark
) {
}