package com.taskmall.rbac;

/**
 * 后台权限点响应模型，前端按模块和排序值展示可分配权限。
 */
public record AdminPermissionResponse(
        Long id,
        String code,
        String name,
        String module,
        String pathPattern,
        String methods,
        String menuPath,
        Integer sortOrder
) {
}