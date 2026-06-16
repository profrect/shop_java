package com.taskmall.user;

import java.time.Instant;

public record TeamMemberResponse(
        Long id,
        String account,
        Integer vipLevel,
        String status,
        Instant joinedAt
) {
    /**
     * 将用户实体转换为团队成员展示模型，只暴露团队列表需要的基础资料。
     */
    public static TeamMemberResponse from(User user) {
        return new TeamMemberResponse(
                user.getId(),
                user.getAccount(),
                user.getVipLevel(),
                user.getStatus().name(),
                user.getCreatedAt()
        );
    }
}