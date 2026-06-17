package com.taskmall.user;

import java.util.List;

/**
 * 后台批量会员控制响应，返回成功范围和未命中的账号，方便运营复核。
 */
public record BatchUpdateMemberControlsResponse(
        int updatedCount,
        List<AdminMemberResponse> updatedMembers,
        List<String> missingAccounts
) {
}