package com.taskmall.user;

/**
 * 后台会员管理筛选项，供会员列表生成 VIP 和分组快捷标签。
 */
public record MemberFilterOptionResponse(
        String key,
        String label,
        long count
) {
}