package com.taskmall.rbac;

import com.taskmall.common.ApiResponse;
import com.taskmall.security.SecurityContext;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 后台 RBAC 接口入口，提供当前权限、角色配置、权限点列表和管理员角色分配能力。
 */
@RestController
@RequestMapping("/rbac")
public class RbacController {

    private final RbacService rbacService;

    /**
     * 注入 RBAC 服务，控制器只负责管理员身份校验和接口路径编排。
     */
    public RbacController(RbacService rbacService) {
        this.rbacService = rbacService;
    }

    /**
     * 查询当前管理员的权限点和菜单范围，前端据此控制后台菜单可见性。
     */
    @GetMapping("/admin/access")
    public ApiResponse<AdminAccessResponse> currentAccess() {
        var admin = SecurityContext.requireAdmin();
        return ApiResponse.ok(rbacService.currentAccess(admin.id()));
    }

    /**
     * 查询全部后台权限点。权限点用于角色配置页勾选，不允许在后台自由创建。
     */
    @GetMapping("/admin/permissions")
    public ApiResponse<List<AdminPermissionResponse>> permissions() {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(rbacService.permissions());
    }

    /**
     * 查询全部后台角色，包含每个角色当前绑定的权限点。
     */
    @GetMapping("/admin/roles")
    public ApiResponse<List<AdminRoleResponse>> roles() {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(rbacService.roles());
    }

    /**
     * 查询可分配角色的管理员列表。普通会员不会进入该列表，避免误授予后台内部权限。
     */
    @GetMapping("/admin/users")
    public ApiResponse<List<AdminUserRoleCandidateResponse>> adminUsers() {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(rbacService.adminUsers());
    }

    /**
     * 新增后台角色。新增角色默认不是内置角色，可用于运营岗位细分。
     */
    @PostMapping("/admin/roles")
    public ApiResponse<AdminRoleResponse> createRole(@Valid @RequestBody SaveAdminRoleRequest request) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(rbacService.saveRole(null, request));
    }

    /**
     * 更新后台角色。权限列表整体替换，保证页面勾选结果和实际授权一致。
     */
    @PutMapping("/admin/roles/{roleId}")
    public ApiResponse<AdminRoleResponse> updateRole(
            @PathVariable Long roleId,
            @Valid @RequestBody SaveAdminRoleRequest request
    ) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(rbacService.saveRole(roleId, request));
    }

    /**
     * 删除自定义后台角色。内置角色会在服务层拒绝删除，避免破坏默认权限模型。
     */
    @DeleteMapping("/admin/roles/{roleId}")
    public ApiResponse<Void> deleteRole(@PathVariable Long roleId) {
        SecurityContext.requireAdmin();
        rbacService.deleteRole(roleId);
        return ApiResponse.ok(null);
    }

    /**
     * 查询管理员角色分配，会员管理页和权限页可用它查看某个管理员的岗位权限。
     */
    @GetMapping("/admin/users/{userId}/roles")
    public ApiResponse<AdminUserRoleAssignmentResponse> userRoleAssignment(@PathVariable Long userId) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(rbacService.userRoleAssignment(userId));
    }

    /**
     * 保存管理员角色分配。只有 ADMIN 用户能被分配后台内部角色。
     */
    @PutMapping("/admin/users/{userId}/roles")
    public ApiResponse<AdminUserRoleAssignmentResponse> assignUserRoles(
            @PathVariable Long userId,
            @Valid @RequestBody AssignAdminRolesRequest request
    ) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(rbacService.assignUserRoles(userId, request));
    }
}