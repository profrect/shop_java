package com.taskmall.rbac;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

import java.util.List;

/**
 * 角色权限关系仓储。关系表没有独立业务生命周期，只提供批量替换授权范围的 SQL 操作。
 */
public interface AdminRolePermissionRepository extends Repository<AdminRole, Long> {

    /**
     * 清空角色当前权限，用于保存角色时整体替换授权范围，避免残留旧权限。
     */
    @Modifying
    @Query(value = "DELETE FROM admin_role_permissions WHERE role_id = :roleId", nativeQuery = true)
    void deleteByRoleId(Long roleId);

    /**
     * 为角色追加一个权限点，保存角色权限时在同一事务内逐条写入。
     */
    @Modifying
    @Query(value = "INSERT INTO admin_role_permissions (role_id, permission_id) VALUES (:roleId, :permissionId)", nativeQuery = true)
    void insertRolePermission(Long roleId, Long permissionId);

    /**
     * 删除指定权限关联，删除角色前先解除权限关系以满足外键约束。
     */
    @Modifying
    @Query(value = "DELETE FROM admin_role_permissions WHERE role_id IN (:roleIds)", nativeQuery = true)
    void deleteByRoleIdIn(List<Long> roleIds);
}