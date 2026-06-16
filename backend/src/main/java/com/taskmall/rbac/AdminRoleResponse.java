package com.taskmall.rbac;

import java.time.Instant;
import java.util.List;

/**
 * 后台角色响应模型，包含角色基础信息和已绑定权限 ID。
 */
public record AdminRoleResponse(
        Long id,
        String code,
        String name,
        String description,
        Boolean enabled,
        Boolean builtIn,
        List<Long> permissionIds,
        Instant createdAt,
        Instant updatedAt
) {
}