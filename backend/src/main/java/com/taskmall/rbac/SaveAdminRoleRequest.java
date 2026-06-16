package com.taskmall.rbac;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * 后台保存角色请求。权限 ID 列表使用整体替换，避免前端增删差异导致授权状态不一致。
 */
public record SaveAdminRoleRequest(
        @NotBlank(message = "角色编码不能为空")
        String code,
        @NotBlank(message = "角色名称不能为空")
        String name,
        String description,
        @NotNull(message = "角色状态不能为空")
        Boolean enabled,
        List<Long> permissionIds
) {
}