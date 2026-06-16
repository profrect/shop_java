package com.taskmall.rbac;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

/**
 * 后台角色仓储，提供角色列表、编码查重和管理员已分配角色读取能力。
 */
public interface AdminRoleRepository extends JpaRepository<AdminRole, Long> {

    /**
     * 按内置角色优先、主键升序展示角色，保证后台角色列表稳定可读。
     */
    List<AdminRole> findAllByOrderByBuiltInDescIdAsc();

    /**
     * 按角色编码读取角色，默认管理员初始化和角色保存都会使用该稳定标识。
     */
    Optional<AdminRole> findByCode(String code);

    /**
     * 保存角色时检查编码是否已被占用，避免两个角色使用同一权限标识。
     */
    boolean existsByCode(String code);

    /**
     * 查询管理员当前启用角色，权限过滤器只信任启用角色，停用角色不会放行接口。
     */
    @Query(value = """
            SELECT role.*
            FROM admin_roles role
            JOIN admin_user_roles user_role ON user_role.role_id = role.id
            WHERE user_role.user_id = :userId AND role.enabled = TRUE
            ORDER BY role.id ASC
            """, nativeQuery = true)
    List<AdminRole> findEnabledRolesByUserId(Long userId);

    /**
     * 查询管理员已分配角色 ID，后台用户角色分配页用它回显勾选状态。
     */
    @Query(value = """
            SELECT user_role.role_id
            FROM admin_user_roles user_role
            WHERE user_role.user_id = :userId
            ORDER BY user_role.role_id ASC
            """, nativeQuery = true)
    List<Long> findRoleIdsByUserId(Long userId);
}