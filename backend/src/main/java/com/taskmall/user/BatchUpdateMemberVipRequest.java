package com.taskmall.user;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * 后台批量调整会员等级请求，支持表格勾选 ID 和手动输入账号两种范围。
 */
public record BatchUpdateMemberVipRequest(
        List<Long> userIds,
        List<@Size(max = 64) String> accounts,
        @NotNull Integer targetVipLevel,
        @Size(max = 255) String remark
) {
}