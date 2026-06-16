package com.taskmall.rbac;

import jakarta.persistence.*;

import java.time.Instant;

/**
 * 后台角色实体。角色用于把管理员分组，再通过角色绑定权限点控制后台菜单和管理接口。
 */
@Entity
@Table(name = "admin_roles")
public class AdminRole {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 64)
    private String code;

    @Column(nullable = false, length = 64)
    private String name;

    @Column(length = 255)
    private String description;

    @Column(nullable = false)
    private Boolean enabled = true;

    @Column(nullable = false)
    private Boolean builtIn = false;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    /**
     * 创建角色时写入时间戳，便于后台审计角色配置变化的创建时间。
     */
    @PrePersist
    void prePersist() {
        var now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    /**
     * 更新角色时刷新时间戳，后台可用它判断最近一次权限配置维护时间。
     */
    @PreUpdate
    void preUpdate() {
        updatedAt = Instant.now();
    }

    /**
     * 返回角色主键，角色权限关系表通过它绑定权限点。
     */
    public Long getId() {
        return id;
    }

    /**
     * 返回角色编码，后台权限判断和固定角色初始化都以编码作为稳定标识。
     */
    public String getCode() {
        return code;
    }

    /**
     * 设置角色编码，调用方必须保证编码已规范化且不与其他角色冲突。
     */
    public void setCode(String code) {
        this.code = code;
    }

    /**
     * 返回角色名称，用于后台角色列表展示。
     */
    public String getName() {
        return name;
    }

    /**
     * 设置角色名称，帮助管理员识别该角色的业务职责。
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * 返回角色说明，描述该角色适用的后台职责边界。
     */
    public String getDescription() {
        return description;
    }

    /**
     * 设置角色说明，空值表示不补充额外说明。
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * 返回角色是否启用，停用角色不会参与后台权限放行。
     */
    public Boolean getEnabled() {
        return enabled;
    }

    /**
     * 设置角色启停状态，停用用于临时收回一组管理员权限。
     */
    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    /**
     * 返回是否为系统内置角色，内置角色承担默认权限模型，不允许随意删除或改造。
     */
    public Boolean getBuiltIn() {
        return builtIn;
    }

    /**
     * 设置内置角色标记，初始化角色使用该字段区分系统角色和自定义角色。
     */
    public void setBuiltIn(Boolean builtIn) {
        this.builtIn = builtIn;
    }

    /**
     * 返回角色创建时间，便于后台展示角色配置的创建顺序。
     */
    public Instant getCreatedAt() {
        return createdAt;
    }

    /**
     * 返回角色最近更新时间，便于管理员识别权限配置是否近期调整过。
     */
    public Instant getUpdatedAt() {
        return updatedAt;
    }
}