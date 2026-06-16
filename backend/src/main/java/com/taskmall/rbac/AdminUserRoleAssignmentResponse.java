package com.taskmall.rbac;

import java.util.List;

/**
 * 管理员角色分配响应，用于后台展示某个管理员当前绑定的内部角色。
 */
public record AdminUserRoleAssignmentResponse(
        Long userId,
        String account,
        List<Long> roleIds
) {
}