package com.taskmall.user;

import java.util.List;

/**
 * 后台批量调整会员等级响应，返回成功结果和未命中的账号，方便运营复核范围。
 */
public record BatchUpdateMemberVipResponse(
        Integer targetVipLevel,
        int updatedCount,
        List<AdminMemberResponse> updatedMembers,
        List<String> missingAccounts
) {
}