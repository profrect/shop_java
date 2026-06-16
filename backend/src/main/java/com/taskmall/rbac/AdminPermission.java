package com.taskmall.rbac;

import jakarta.persistence.*;

import java.time.Instant;

/**
 * 后台权限点实体。权限点同时描述管理接口边界和菜单入口，用于统一控制可见与可调用范围。
 */
@Entity
@Table(name = "admin_permissions")
public class AdminPermission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 96)
    private String code;

    @Column(nullable = false, length = 64)
    private String name;

    @Column(nullable = false, length = 64)
    private String module;

    @Column(length = 160)
    private String pathPattern;

    @Column(length = 64)
    private String methods;

    @Column(length = 128)
    private String menuPath;

    @Column(nullable = false)
    private Integer sortOrder = 0;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    /**
     * 创建权限点时写入时间戳，权限点通常由迁移初始化，时间可辅助排查版本差异。
     */
    @PrePersist
    void prePersist() {
        createdAt = Instant.now();
    }

    /**
     * 返回权限点主键，角色权限关系表通过它绑定具体授权项。
     */
    public Long getId() {
        return id;
    }

    /**
     * 返回权限编码，前端菜单和后端接口判断都以它作为稳定授权标识。
     */
    public String getCode() {
        return code;
    }

    /**
     * 设置权限编码，初始化或扩展权限点时必须保持全局唯一。
     */
    public void setCode(String code) {
        this.code = code;
    }

    /**
     * 返回权限名称，用于后台角色配置页展示给管理员。
     */
    public String getName() {
        return name;
    }

    /**
     * 设置权限名称，名称应描述管理员能执行的业务动作。
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * 返回权限所属模块，后台按模块分组展示权限点。
     */
    public String getModule() {
        return module;
    }

    /**
     * 设置权限所属模块，模块用于把菜单和接口权限组织到同一业务域。
     */
    public void setModule(String module) {
        this.module = module;
    }

    /**
     * 返回接口路径匹配规则，后台请求会按它判断是否允许调用。
     */
    public String getPathPattern() {
        return pathPattern;
    }

    /**
     * 设置接口路径匹配规则，空值表示该权限只参与菜单展示不参与接口拦截。
     */
    public void setPathPattern(String pathPattern) {
        this.pathPattern = pathPattern;
    }

    /**
     * 返回允许的 HTTP 方法集合，逗号分隔，空值代表不限方法。
     */
    public String getMethods() {
        return methods;
    }

    /**
     * 设置允许的 HTTP 方法集合，用于区分只读权限和写操作权限。
     */
    public void setMethods(String methods) {
        this.methods = methods;
    }

    /**
     * 返回该权限关联的后台菜单路径，前端按它生成可见菜单。
     */
    public String getMenuPath() {
        return menuPath;
    }

    /**
     * 设置后台菜单路径，空值表示该权限不单独暴露菜单入口。
     */
    public void setMenuPath(String menuPath) {
        this.menuPath = menuPath;
    }

    /**
     * 返回排序值，权限和菜单展示按该值稳定排序。
     */
    public Integer getSortOrder() {
        return sortOrder;
    }

    /**
     * 设置排序值，数值越小越靠前展示。
     */
    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    /**
     * 返回权限点创建时间，便于排查权限初始化版本。
     */
    public Instant getCreatedAt() {
        return createdAt;
    }
}