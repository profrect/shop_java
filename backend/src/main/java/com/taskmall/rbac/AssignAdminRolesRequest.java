package com.taskmall.rbac;

import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * 后台分配管理员角色请求。角色 ID 列表整体替换，保证页面勾选结果就是最终授权状态。
 */
public record AssignAdminRolesRequest(
        @NotNull(message = "角色列表不能为空")
        List<Long> roleIds
) {
}