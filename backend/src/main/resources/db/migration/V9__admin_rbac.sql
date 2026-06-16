CREATE TABLE admin_roles (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '后台角色主键ID',
    code VARCHAR(64) NOT NULL UNIQUE COMMENT '角色编码',
    name VARCHAR(64) NOT NULL COMMENT '角色名称',
    description VARCHAR(255) NULL COMMENT '角色说明',
    enabled BOOLEAN NOT NULL DEFAULT TRUE COMMENT '是否启用',
    built_in BOOLEAN NOT NULL DEFAULT FALSE COMMENT '是否内置角色',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间',
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '更新时间',
    INDEX idx_admin_roles_enabled (enabled)
) COMMENT='后台角色表';

CREATE TABLE admin_permissions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '后台权限主键ID',
    code VARCHAR(96) NOT NULL UNIQUE COMMENT '权限编码',
    name VARCHAR(64) NOT NULL COMMENT '权限名称',
    module VARCHAR(64) NOT NULL COMMENT '权限所属模块',
    path_pattern VARCHAR(160) NULL COMMENT '接口路径匹配规则',
    methods VARCHAR(64) NULL COMMENT '允许的请求方法',
    menu_path VARCHAR(128) NULL COMMENT '关联后台菜单路径',
    sort_order INT NOT NULL DEFAULT 0 COMMENT '排序值',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间',
    INDEX idx_admin_permissions_module (module),
    INDEX idx_admin_permissions_sort (sort_order)
) COMMENT='后台权限点表';

CREATE TABLE admin_role_permissions (
    role_id BIGINT NOT NULL COMMENT '后台角色ID',
    permission_id BIGINT NOT NULL COMMENT '后台权限ID',
    PRIMARY KEY (role_id, permission_id),
    CONSTRAINT fk_admin_role_permissions_role FOREIGN KEY (role_id) REFERENCES admin_roles(id),
    CONSTRAINT fk_admin_role_permissions_permission FOREIGN KEY (permission_id) REFERENCES admin_permissions(id)
) COMMENT='后台角色权限关联表';

CREATE TABLE admin_user_roles (
    user_id BIGINT NOT NULL COMMENT '管理员用户ID',
    role_id BIGINT NOT NULL COMMENT '后台角色ID',
    PRIMARY KEY (user_id, role_id),
    CONSTRAINT fk_admin_user_roles_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_admin_user_roles_role FOREIGN KEY (role_id) REFERENCES admin_roles(id)
) COMMENT='管理员用户角色关联表';

INSERT INTO admin_roles (code, name, description, enabled, built_in) VALUES
    ('SUPER_ADMIN', '超级管理员', '拥有后台全部菜单和管理接口权限', TRUE, TRUE),
    ('OPERATIONS', '运营管理员', '负责会员、任务、VIP、内容和报表查看', TRUE, TRUE),
    ('FINANCE', '财务管理员', '负责充值提现审核、财务口径和操作日志查看', TRUE, TRUE);

INSERT INTO admin_permissions (code, name, module, path_pattern, methods, menu_path, sort_order) VALUES
    ('dashboard:view', '控制台查看', '控制台', '/reports/admin/overview', 'GET', '/admin/', 10),
    ('member:view', '会员查看', '会员管理', '/member/admin/members', 'GET', '/admin/members', 20),
    ('member:write', '会员状态管理', '会员管理', '/member/admin/members/**', 'PUT', '/admin/members', 21),
    ('kyc:view', '实名审核查看', '实名审核', '/member/admin/kyc-applications', 'GET', '/admin/kyc-reviews', 30),
    ('kyc:review', '实名审核操作', '实名审核', '/member/admin/kyc-applications/**', 'POST', '/admin/kyc-reviews', 31),
    ('wallet:recharge:view', '充值订单查看', '账单管理', '/wallet/admin/recharge-orders', 'GET', '/admin/orders', 40),
    ('wallet:recharge:review', '充值审核', '账单管理', '/wallet/admin/recharge-orders/**', 'POST', '/admin/orders', 41),
    ('wallet:withdraw:view', '提现订单查看', '账单管理', '/wallet/admin/withdraw-orders', 'GET', '/admin/orders', 42),
    ('wallet:withdraw:review', '提现审核', '账单管理', '/wallet/admin/withdraw-orders/**', 'POST', '/admin/orders', 43),
    ('task:view', '任务配置查看', '任务配置', '/tasks/admin', 'GET', '/admin/tasks', 50),
    ('task:write', '任务配置维护', '任务配置', '/tasks/admin**', 'POST,PUT', '/admin/tasks', 51),
    ('vip:view', 'VIP 配置查看', 'VIP 配置', '/vip/admin/levels', 'GET', '/admin/vip-levels', 60),
    ('vip:write', 'VIP 配置维护', 'VIP 配置', '/vip/admin/levels', 'POST', '/admin/vip-levels', 61),
    ('content:view', '内容配置查看', '内容管理', '/content/admin/**', 'GET', '/admin/contents', 70),
    ('content:write', '内容配置维护', '内容管理', '/content/admin/**', 'POST,PUT', '/admin/contents', 71),
    ('audit:view', '操作日志查看', '操作日志', '/audit/admin/operation-logs', 'GET', '/admin/audit-logs', 80),
    ('report:view', '综合报表查看', '报表管理', '/reports/admin/**', 'GET', '/admin/reports', 90),
    ('rbac:view', '角色权限查看', '权限管理', '/rbac/admin/**', 'GET', '/admin/rbac', 100),
    ('rbac:write', '角色权限维护', '权限管理', '/rbac/admin/**', 'POST,PUT,DELETE', '/admin/rbac', 101);

INSERT INTO admin_role_permissions (role_id, permission_id)
SELECT role.id, permission.id
FROM admin_roles role
JOIN admin_permissions permission
WHERE role.code = 'SUPER_ADMIN';

INSERT INTO admin_role_permissions (role_id, permission_id)
SELECT role.id, permission.id
FROM admin_roles role
JOIN admin_permissions permission ON permission.code IN (
    'dashboard:view', 'member:view', 'member:write', 'kyc:view', 'kyc:review',
    'task:view', 'task:write', 'vip:view', 'vip:write', 'content:view', 'content:write', 'report:view'
)
WHERE role.code = 'OPERATIONS';

INSERT INTO admin_role_permissions (role_id, permission_id)
SELECT role.id, permission.id
FROM admin_roles role
JOIN admin_permissions permission ON permission.code IN (
    'dashboard:view', 'wallet:recharge:view', 'wallet:recharge:review',
    'wallet:withdraw:view', 'wallet:withdraw:review', 'audit:view', 'report:view'
)
WHERE role.code = 'FINANCE';

INSERT INTO admin_user_roles (user_id, role_id)
SELECT admin_user.id, role.id
FROM users admin_user
JOIN admin_roles role ON role.code = 'SUPER_ADMIN'
WHERE admin_user.role = 'ADMIN';