package com.taskmall.user;

import com.taskmall.securityaccount.LoginLogResponse;

import java.math.BigDecimal;
import java.util.List;

/**
 * 会员运营详情，按会员聚合钱包流水、登录记录和直属团队，只读展示不改变业务状态。
 */
public record MemberOpsDetailResponse(
        MemberOpsMemberResponse member,
        BigDecimal ledgerIncomeAmount,
        BigDecimal ledgerOutcomeAmount,
        List<MemberOpsLedgerResponse> recentLedgers,
        List<LoginLogResponse> recentLoginLogs,
        List<MemberOpsTeamMemberResponse> directMembers
) {
}