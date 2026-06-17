package com.taskmall.user;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 后台新增会员请求。只创建普通会员和钱包，不绕过资金链路写入余额。
 */
public record CreateAdminMemberRequest(
        @NotBlank @Size(min = 4, max = 64) String account,
        @NotBlank @Size(min = 6, max = 64) String password,
        @Min(0) Integer vipLevel,
        Long parentId,
        @Size(max = 32) String parentInviteCode,
        UserStatus status,
        @Size(max = 16) String languageCode,
        @Size(max = 64) String memberGroup,
        Boolean withdrawEnabled,
        Boolean taskEnabled,
        Boolean upgradeRebateEnabled,
        Boolean inviteEnabled
) {
}