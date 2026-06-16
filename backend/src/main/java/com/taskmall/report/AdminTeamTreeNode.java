package com.taskmall.report;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * 后台团队层级树节点，按邀请关系展示会员、团队规模和已结算返佣口径。
 */
public record AdminTeamTreeNode(
        Long userId,
        String account,
        Integer vipLevel,
        String status,
        Long parentId,
        int directCount,
        int totalTeamCount,
        long commissionCount,
        BigDecimal commissionAmount,
        BigDecimal commissionBaseAmount,
        Instant joinedAt,
        List<AdminTeamTreeNode> children
) {
}