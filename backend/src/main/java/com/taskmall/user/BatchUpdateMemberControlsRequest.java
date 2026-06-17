package com.taskmall.user;

import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * 后台批量会员控制请求，支持表格勾选和账号逐行输入两种范围。
 */
public record BatchUpdateMemberControlsRequest(
        List<Long> userIds,
        List<@Size(max = 64) String> accounts,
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