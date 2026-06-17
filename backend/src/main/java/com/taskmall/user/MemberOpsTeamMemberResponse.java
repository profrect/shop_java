package com.taskmall.user;

import java.time.Instant;

/**
 * 会员运营直属下级展示项，用于后台快速判断团队归属和等级状态。
 */
public record MemberOpsTeamMemberResponse(
        Long id,
        String account,
        Integer vipLevel,
        String status,
        Instant createdAt
) {
}