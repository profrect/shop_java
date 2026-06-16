package com.taskmall.rbac;

import com.taskmall.common.BusinessException;
import com.taskmall.security.ForbiddenException;
import com.taskmall.user.UserRepository;
import com.taskmall.user.UserRole;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * 后台 RBAC 服务。ADMIN 角色仍是后台硬边界，RBAC 只在管理员内部细分菜单和接口权限。
 */
@Service
public class RbacService {

    private static final String SUPER_ADMIN_CODE = "SUPER_ADMIN";

    private final AdminRoleRepository roleRepository;
    private final AdminPermissionRepository permissionRepository;
    private final AdminRolePermissionRepository rolePermissionRepository;
    private final AdminUserRoleRepository userRoleRepository;
    private final UserRepository userRepository;

    /**
     * 注入角色、权限、关系和用户仓储，所有授权变更在服务层事务内整体完成。
     */
    public RbacService(
            AdminRoleRepository roleRepository,
            AdminPermissionRepository permissionRepository,
            AdminRolePermissionRepository rolePermissionRepository,
            AdminUserRoleRepository userRoleRepository,
            UserRepository userRepository
    ) {
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
        this.rolePermissionRepository = rolePermissionRepository;
        this.userRoleRepository = userRoleRepository;
        this.userRepository = userRepository;
    }

    /**
     * 查询当前管理员访问能力。未分配角色的超级管理员会自动补齐默认角色，避免升级迁移后锁死后台。
     */
    @Transactional
    public AdminAccessResponse currentAccess(Long adminUserId) {
        ensureAdminUserHasFallbackRole(adminUserId);
        var permissions = permissionRepository.findGrantedPermissionsByUserId(adminUserId);
        var permissionCodes = permissions.stream().map(AdminPermission::getCode).distinct().toList();
        var menuPaths = permissions.stream()
                .map(AdminPermission::getMenuPath)
                .filter(path -> path != null && !path.isBlank())
                .distinct()
                .toList();
        var roles = roleRepository.findEnabledRolesByUserId(adminUserId).stream()
                .map(role -> toRoleResponse(role, permissionRepository.findPermissionIdsByRoleId(role.getId())))
                .toList();
        return new AdminAccessResponse(permissionCodes, menuPaths, roles);
    }

    /**
     * 判断管理员是否可以访问某个后台管理请求。超级管理员角色拥有全部权限，其他角色按权限点匹配。
     */
    @Transactional
    public boolean canAccess(Long adminUserId, String method, String path) {
        if ("GET".equalsIgnoreCase(method) && "/rbac/admin/access".equals(path)) {
            return true;
        }
        ensureAdminUserHasFallbackRole(adminUserId);
        var roles = roleRepository.findEnabledRolesByUserId(adminUserId);
        if (roles.stream().anyMatch(role -> SUPER_ADMIN_CODE.equals(role.getCode()))) {
            return true;
        }
        return permissionRepository.findGrantedPermissionsByUserId(adminUserId).stream()
                .anyMatch(permission -> matches(permission, method, path));
    }

    /**
     * 查询全部后台权限点。权限点由系统迁移维护，后台只负责分配，不允许随意新增破坏安全边界。
     */
    @Transactional(readOnly = true)
    public List<AdminPermissionResponse> permissions() {
        return permissionRepository.findAllByOrderBySortOrderAscIdAsc().stream()
                .map(this::toPermissionResponse)
                .toList();
    }

    /**
     * 查询全部后台角色。每个角色附带权限 ID，前端可直接回显权限勾选状态。
     */
    @Transactional(readOnly = true)
    public List<AdminRoleResponse> roles() {
        return roleRepository.findAllByOrderByBuiltInDescIdAsc().stream()
                .map(role -> toRoleResponse(role, permissionRepository.findPermissionIdsByRoleId(role.getId())))
                .toList();
    }

    /**
     * 查询可分配后台内部角色的管理员列表。只返回 ADMIN 用户，避免普通会员进入角色分配范围。
     */
    @Transactional(readOnly = true)
    public List<AdminUserRoleCandidateResponse> adminUsers() {
        return userRepository.findByRoleOrderByIdDesc(UserRole.ADMIN).stream()
                .map(user -> new AdminUserRoleCandidateResponse(
                        user.getId(),
                        user.getAccount(),
                        user.getStatus(),
                        roleRepository.findRoleIdsByUserId(user.getId()),
                        user.getCreatedAt()
                ))
                .toList();
    }

    /**
     * 保存后台角色。角色编码作为稳定标识，权限列表整体替换，避免残留旧授权造成越权。
     */
    @Transactional
    public AdminRoleResponse saveRole(Long roleId, SaveAdminRoleRequest request) {
        var code = normalizeRoleCode(request.code());
        var role = roleId == null ? new AdminRole() : roleRepository.findById(roleId)
                .orElseThrow(() -> new BusinessException("ADMIN_ROLE_NOT_FOUND", "后台角色不存在"));
        if (roleId == null && roleRepository.existsByCode(code)) {
            throw new BusinessException("ADMIN_ROLE_CODE_EXISTS", "后台角色编码已存在");
        }
        if (roleId != null && Boolean.TRUE.equals(role.getBuiltIn()) && !role.getCode().equals(code)) {
            throw new BusinessException("BUILT_IN_ROLE_CODE_LOCKED", "内置角色编码不能修改");
        }
        if (roleId != null && !role.getCode().equals(code)) {
            roleRepository.findByCode(code).ifPresent(conflict -> {
                throw new BusinessException("ADMIN_ROLE_CODE_EXISTS", "后台角色编码已存在");
            });
        }

        role.setCode(code);
        role.setName(request.name().trim());
        role.setDescription(cleanOptional(request.description()));
        role.setEnabled(request.enabled());
        if (role.getBuiltIn() == null) {
            role.setBuiltIn(false);
        }
        var savedRole = roleRepository.save(role);
        replaceRolePermissions(savedRole.getId(), request.permissionIds());
        return toRoleResponse(savedRole, permissionRepository.findPermissionIdsByRoleId(savedRole.getId()));
    }

    /**
     * 删除自定义后台角色。内置角色承载默认安全模型，不允许删除，避免破坏默认管理员和基础岗位。
     */
    @Transactional
    public void deleteRole(Long roleId) {
        var role = roleRepository.findById(roleId)
                .orElseThrow(() -> new BusinessException("ADMIN_ROLE_NOT_FOUND", "后台角色不存在"));
        if (Boolean.TRUE.equals(role.getBuiltIn())) {
            throw new BusinessException("BUILT_IN_ROLE_DELETE_DENIED", "内置角色不能删除");
        }
        userRoleRepository.deleteByRoleIdIn(List.of(roleId));
        rolePermissionRepository.deleteByRoleIdIn(List.of(roleId));
        roleRepository.delete(role);
    }

    /**
     * 查询某个管理员的角色分配。只有 ADMIN 用户能被分配后台内部角色。
     */
    @Transactional(readOnly = true)
    public AdminUserRoleAssignmentResponse userRoleAssignment(Long userId) {
        var user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "用户不存在"));
        if (user.getRole() != UserRole.ADMIN) {
            throw new BusinessException("USER_NOT_ADMIN", "只能给管理员分配后台角色");
        }
        return new AdminUserRoleAssignmentResponse(user.getId(), user.getAccount(), roleRepository.findRoleIdsByUserId(userId));
    }

    /**
     * 保存管理员角色分配。先确认目标用户仍是 ADMIN，再整体替换角色，避免普通会员被错误授予后台权限。
     */
    @Transactional
    public AdminUserRoleAssignmentResponse assignUserRoles(Long userId, AssignAdminRolesRequest request) {
        var user = userRepository.findLockedById(userId)
                .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "用户不存在"));
        if (user.getRole() != UserRole.ADMIN) {
            throw new BusinessException("USER_NOT_ADMIN", "只能给管理员分配后台角色");
        }
        var roleIds = distinctIds(request.roleIds());
        if (!roleIds.isEmpty() && roleRepository.findAllById(roleIds).size() != roleIds.size()) {
            throw new BusinessException("ADMIN_ROLE_NOT_FOUND", "存在无效后台角色");
        }
        userRoleRepository.deleteByUserId(userId);
        roleIds.forEach(roleId -> userRoleRepository.insertUserRole(userId, roleId));
        return new AdminUserRoleAssignmentResponse(user.getId(), user.getAccount(), roleIds);
    }

    /**
     * 给管理员补齐超级管理员角色。该方法用于启动初始化和迁移后兜底，不会给普通会员提权。
     */
    @Transactional
    public void ensureSuperAdminRole(Long adminUserId) {
        var user = userRepository.findById(adminUserId)
                .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "用户不存在"));
        if (user.getRole() != UserRole.ADMIN) {
            return;
        }
        if (!roleRepository.findRoleIdsByUserId(adminUserId).isEmpty()) {
            return;
        }
        var superAdmin = roleRepository.findByCode(SUPER_ADMIN_CODE)
                .orElseThrow(() -> new BusinessException("SUPER_ADMIN_ROLE_MISSING", "超级管理员角色未初始化"));
        userRoleRepository.insertUserRole(adminUserId, superAdmin.getId());
    }

    /**
     * 确认管理员至少有一个角色。无角色的管理员只在兜底场景补超级管理员，避免后台升级后无法登录。
     */
    private void ensureAdminUserHasFallbackRole(Long adminUserId) {
        if (roleRepository.findRoleIdsByUserId(adminUserId).isEmpty()) {
            ensureSuperAdminRole(adminUserId);
        }
    }

    /**
     * 整体替换角色权限点，先校验权限 ID 全部有效，再删除旧关系并写入新关系。
     */
    private void replaceRolePermissions(Long roleId, List<Long> permissionIds) {
        var ids = distinctIds(permissionIds);
        if (!ids.isEmpty() && permissionRepository.findAllById(ids).size() != ids.size()) {
            throw new BusinessException("ADMIN_PERMISSION_NOT_FOUND", "存在无效权限点");
        }
        rolePermissionRepository.deleteByRoleId(roleId);
        ids.forEach(permissionId -> rolePermissionRepository.insertRolePermission(roleId, permissionId));
    }

    /**
     * 判断权限点是否匹配请求方法和路径，写权限和读权限在这里被严格区分。
     */
    private boolean matches(AdminPermission permission, String method, String path) {
        return matchesMethod(permission.getMethods(), method) && matchesPath(permission.getPathPattern(), path);
    }

    /**
     * 匹配 HTTP 方法。权限点未配置方法时表示不限制方法，配置后必须精确命中。
     */
    private boolean matchesMethod(String methods, String method) {
        if (methods == null || methods.isBlank()) {
            return true;
        }
        var normalizedMethod = method.toUpperCase(Locale.ROOT);
        for (var allowedMethod : methods.split(",")) {
            if (allowedMethod.trim().equalsIgnoreCase(normalizedMethod)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 匹配后台路径。支持精确匹配、前缀匹配和 /** 子路径匹配，覆盖当前管理接口形态。
     */
    private boolean matchesPath(String pattern, String path) {
        if (pattern == null || pattern.isBlank()) {
            return true;
        }
        if (pattern.equals(path)) {
            return true;
        }
        if (pattern.endsWith("/**")) {
            var prefix = pattern.substring(0, pattern.length() - 3);
            return path.equals(prefix) || path.startsWith(prefix + "/");
        }
        if (pattern.endsWith("**")) {
            var prefix = pattern.substring(0, pattern.length() - 2);
            return path.startsWith(prefix);
        }
        return false;
    }

    /**
     * 规范化角色编码，统一转大写并替换空白，避免前端输入造成同义编码分裂。
     */
    private String normalizeRoleCode(String code) {
        return code.trim().toUpperCase(Locale.ROOT).replaceAll("\\s+", "_");
    }

    /**
     * 去重 ID 列表并保持原顺序，整体替换关系时避免重复主键写入失败。
     */
    private List<Long> distinctIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return ids.stream().filter(id -> id != null).collect(java.util.stream.Collectors.collectingAndThen(
                java.util.stream.Collectors.toCollection(LinkedHashSet::new),
                List::copyOf
        ));
    }

    /**
     * 清理可选文本字段，空白说明统一存为空值，避免后台展示无意义空格。
     */
    private String cleanOptional(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    /**
     * 转换角色响应。权限 ID 由关系表独立读取，保证角色基础信息和授权范围同步返回。
     */
    private AdminRoleResponse toRoleResponse(AdminRole role, List<Long> permissionIds) {
        return new AdminRoleResponse(
                role.getId(),
                role.getCode(),
                role.getName(),
                role.getDescription(),
                role.getEnabled(),
                role.getBuiltIn(),
                permissionIds,
                role.getCreatedAt(),
                role.getUpdatedAt()
        );
    }

    /**
     * 转换权限响应。权限点只读展示，前端不能直接修改接口边界定义。
     */
    private AdminPermissionResponse toPermissionResponse(AdminPermission permission) {
        return new AdminPermissionResponse(
                permission.getId(),
                permission.getCode(),
                permission.getName(),
                permission.getModule(),
                permission.getPathPattern(),
                permission.getMethods(),
                permission.getMenuPath(),
                permission.getSortOrder()
        );
    }
}