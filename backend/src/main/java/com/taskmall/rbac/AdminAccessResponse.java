package com.taskmall.rbac;

import java.util.List;

/**
 * 管理员当前权限响应。前端登录后使用它控制菜单显示和页面访问。
 */
public record AdminAccessResponse(
        List<String> permissionCodes,
        List<String> menuPaths,
        List<AdminRoleResponse> roles
) {
}