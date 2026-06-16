package com.taskmall.rbac;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

import java.util.List;

/**
 * 管理员角色关系仓储。它负责把 ADMIN 用户绑定到后台内部角色。
 */
public interface AdminUserRoleRepository extends Repository<AdminRole, Long> {

    /**
     * 清空管理员当前角色，用于保存分配时整体替换授权范围。
     */
    @Modifying
    @Query(value = "DELETE FROM admin_user_roles WHERE user_id = :userId", nativeQuery = true)
    void deleteByUserId(Long userId);

    /**
     * 为管理员追加一个角色，调用方必须先确认该用户是 ADMIN。
     */
    @Modifying
    @Query(value = "INSERT INTO admin_user_roles (user_id, role_id) VALUES (:userId, :roleId)", nativeQuery = true)
    void insertUserRole(Long userId, Long roleId);

    /**
     * 删除指定角色和所有管理员的绑定，删除角色前用它清理外键关系。
     */
    @Modifying
    @Query(value = "DELETE FROM admin_user_roles WHERE role_id IN (:roleIds)", nativeQuery = true)
    void deleteByRoleIdIn(List<Long> roleIds);
}