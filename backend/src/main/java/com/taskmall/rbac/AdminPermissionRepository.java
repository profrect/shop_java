package com.taskmall.rbac;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * 后台权限点仓储，提供权限配置列表和管理员实际权限读取能力。
 */
public interface AdminPermissionRepository extends JpaRepository<AdminPermission, Long> {

    /**
     * 按排序值和主键读取全部权限点，后台角色配置页用它稳定展示权限树。
     */
    List<AdminPermission> findAllByOrderBySortOrderAscIdAsc();

    /**
     * 查询管理员通过启用角色获得的权限点，权限过滤器用它判断接口和菜单边界。
     */
    @Query(value = """
            SELECT DISTINCT permission.*
            FROM admin_permissions permission
            JOIN admin_role_permissions role_permission ON role_permission.permission_id = permission.id
            JOIN admin_user_roles user_role ON user_role.role_id = role_permission.role_id
            JOIN admin_roles role ON role.id = user_role.role_id
            WHERE user_role.user_id = :userId AND role.enabled = TRUE
            ORDER BY permission.sort_order ASC, permission.id ASC
            """, nativeQuery = true)
    List<AdminPermission> findGrantedPermissionsByUserId(Long userId);

    /**
     * 查询角色已绑定权限 ID，后台编辑角色权限时用它回显当前授权范围。
     */
    @Query(value = """
            SELECT role_permission.permission_id
            FROM admin_role_permissions role_permission
            WHERE role_permission.role_id = :roleId
            ORDER BY role_permission.permission_id ASC
            """, nativeQuery = true)
    List<Long> findPermissionIdsByRoleId(Long roleId);
}