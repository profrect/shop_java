package com.taskmall.rbac;

import com.taskmall.user.UserStatus;

import java.time.Instant;
import java.util.List;

/**
 * 后台管理员角色分配列表响应，用于权限管理页展示可分配内部角色的管理员账号。
 */
public record AdminUserRoleCandidateResponse(
        Long userId,
        String account,
        UserStatus status,
        List<Long> roleIds,
        Instant createdAt
) {
}