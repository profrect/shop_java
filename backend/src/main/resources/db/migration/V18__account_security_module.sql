ALTER TABLE users
    ADD COLUMN fund_password_hash VARCHAR(255) NULL COMMENT '资金密码哈希' AFTER password_hash,
    ADD COLUMN password_updated_at DATETIME(6) NULL COMMENT '登录密码更新时间' AFTER fund_password_hash,
    ADD COLUMN fund_password_updated_at DATETIME(6) NULL COMMENT '资金密码更新时间' AFTER password_updated_at,
    ADD COLUMN google_auth_secret VARCHAR(128) NULL COMMENT 'Google Auth 密钥' AFTER fund_password_updated_at,
    ADD COLUMN google_auth_enabled BOOLEAN NOT NULL DEFAULT FALSE COMMENT '是否启用 Google Auth' AFTER google_auth_secret,
    ADD COLUMN telegram_username VARCHAR(64) NULL COMMENT 'Telegram 用户名' AFTER google_auth_enabled,
    ADD COLUMN telegram_chat_id VARCHAR(64) NULL COMMENT 'Telegram 聊天ID' AFTER telegram_username;

UPDATE users
SET password_updated_at = created_at
WHERE password_updated_at IS NULL;

CREATE INDEX idx_users_google_auth_enabled ON users (google_auth_enabled);

CREATE TABLE login_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '登录日志主键ID',
    user_id BIGINT NULL COMMENT '登录用户ID',
    account VARCHAR(64) NOT NULL COMMENT '登录账号',
    role VARCHAR(32) NULL COMMENT '登录角色',
    success BOOLEAN NOT NULL COMMENT '是否登录成功',
    failure_reason VARCHAR(96) NULL COMMENT '失败原因',
    ip_address VARCHAR(64) NULL COMMENT '登录IP地址',
    user_agent VARCHAR(512) NULL COMMENT '浏览器用户代理',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间',
    INDEX idx_login_logs_user_created (user_id, created_at),
    INDEX idx_login_logs_account_created (account, created_at),
    INDEX idx_login_logs_success_created (success, created_at),
    CONSTRAINT fk_login_logs_user FOREIGN KEY (user_id) REFERENCES users(id)
) COMMENT='用户登录日志表';

CREATE TABLE password_reset_requests (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '密码找回申请主键ID',
    user_id BIGINT NOT NULL COMMENT '申请用户ID',
    account VARCHAR(64) NOT NULL COMMENT '申请账号',
    new_password_hash VARCHAR(255) NOT NULL COMMENT '新登录密码哈希',
    contact VARCHAR(128) NOT NULL COMMENT '联系信息',
    remark VARCHAR(255) NULL COMMENT '申请备注',
    status VARCHAR(32) NOT NULL DEFAULT 'PENDING' COMMENT '申请审核状态',
    review_remark VARCHAR(255) NULL COMMENT '审核备注',
    reviewed_by BIGINT NULL COMMENT '审核管理员ID',
    reviewed_at DATETIME(6) NULL COMMENT '审核时间',
    ip_address VARCHAR(64) NULL COMMENT '申请IP地址',
    user_agent VARCHAR(512) NULL COMMENT '浏览器用户代理',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间',
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '更新时间',
    INDEX idx_password_reset_requests_user_status (user_id, status),
    INDEX idx_password_reset_requests_status_created (status, created_at),
    CONSTRAINT fk_password_reset_requests_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_password_reset_requests_reviewer FOREIGN KEY (reviewed_by) REFERENCES users(id)
) COMMENT='密码找回审核申请表';

INSERT INTO admin_permissions (code, name, module, path_pattern, methods, menu_path, sort_order)
VALUES
    ('account-security:view', '账号安全查看', '账号安全', '/security/admin/**', 'GET', '/admin/account-security', 160),
    ('account-security:write', '账号安全维护', '账号安全', '/security/admin/**', 'POST,PUT', '/admin/account-security', 161);

INSERT INTO admin_role_permissions (role_id, permission_id)
SELECT role.id, permission.id
FROM admin_roles role
JOIN admin_permissions permission ON permission.code IN ('account-security:view', 'account-security:write')
WHERE role.code IN ('SUPER_ADMIN', 'OPERATIONS');