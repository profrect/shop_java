package com.taskmall.user;

import java.util.List;

public record TeamOverview(
        String inviteCode,
        long directCount,
        List<TeamMemberResponse> directMembers
) {
    /**
     * 记录结构只承载团队展示数据，团队归属计算放在会员服务中保持口径统一。
     */
    public TeamOverview {
    }
}