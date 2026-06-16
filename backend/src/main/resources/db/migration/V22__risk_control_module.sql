CREATE TABLE risk_ip_rules (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    rule_type VARCHAR(32) NOT NULL,
    scope VARCHAR(32) NOT NULL DEFAULT 'ALL',
    ip_pattern VARCHAR(128) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    remark VARCHAR(500) NULL,
    created_by BIGINT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    INDEX idx_risk_ip_rules_enabled_scope (enabled, scope),
    INDEX idx_risk_ip_rules_pattern (ip_pattern)
);

CREATE TABLE risk_rate_limit_rules (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    rule_code VARCHAR(64) NOT NULL UNIQUE,
    name VARCHAR(128) NOT NULL,
    path_pattern VARCHAR(256) NOT NULL,
    methods VARCHAR(128) NOT NULL DEFAULT '*',
    window_seconds INT NOT NULL DEFAULT 60,
    max_requests INT NOT NULL DEFAULT 60,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    sort_order INT NOT NULL DEFAULT 0,
    remark VARCHAR(500) NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    INDEX idx_risk_rate_limit_rules_enabled_sort (enabled, sort_order, id)
);

CREATE TABLE sensitive_operation_rules (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    operation_code VARCHAR(64) NOT NULL UNIQUE,
    name VARCHAR(128) NOT NULL,
    fund_password_required BOOLEAN NOT NULL DEFAULT FALSE,
    google_auth_required BOOLEAN NOT NULL DEFAULT FALSE,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    remark VARCHAR(500) NULL,
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6)
);

CREATE TABLE cloudflare_firewall_rules (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    rule_type VARCHAR(32) NOT NULL,
    target_type VARCHAR(32) NOT NULL,
    target_value VARCHAR(128) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    cloudflare_sync_enabled BOOLEAN NOT NULL DEFAULT FALSE,
    external_rule_id VARCHAR(128) NULL,
    sync_status VARCHAR(64) NOT NULL DEFAULT 'LOCAL_ONLY',
    remark VARCHAR(500) NULL,
    created_by BIGINT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    INDEX idx_cloudflare_firewall_rules_enabled (enabled),
    INDEX idx_cloudflare_firewall_rules_target (target_type, target_value)
);

CREATE TABLE upload_security_policies (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    policy_code VARCHAR(64) NOT NULL UNIQUE,
    name VARCHAR(128) NOT NULL,
    max_file_size_mb INT NOT NULL DEFAULT 5,
    allowed_extensions VARCHAR(500) NOT NULL,
    allowed_mime_types VARCHAR(1000) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    remark VARCHAR(500) NULL,
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6)
);

CREATE TABLE risk_events (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    event_type VARCHAR(64) NOT NULL,
    decision VARCHAR(32) NOT NULL,
    ip_address VARCHAR(64) NULL,
    user_id BIGINT NULL,
    account VARCHAR(64) NULL,
    method VARCHAR(16) NULL,
    path VARCHAR(512) NULL,
    rule_id BIGINT NULL,
    rule_code VARCHAR(64) NULL,
    message VARCHAR(500) NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    INDEX idx_risk_events_created_at (created_at),
    INDEX idx_risk_events_ip (ip_address),
    INDEX idx_risk_events_user_id (user_id),
    INDEX idx_risk_events_type_decision (event_type, decision)
);

INSERT INTO risk_rate_limit_rules (rule_code, name, path_pattern, methods, window_seconds, max_requests, enabled, sort_order, remark)
VALUES
    ('AUTH_LOGIN', '登录限流', '/auth/**', 'POST', 60, 30, TRUE, 10, '限制登录、注册和找回密码等认证入口，降低撞库和刷接口风险。'),
    ('WALLET_WITHDRAW', '提现申请限流', '/wallet/withdraw-orders', 'POST', 60, 10, TRUE, 20, '提现申请会冻结资金，限流用于降低异常频繁冻结。'),
    ('PAYMENT_TRANSFER', '站内转账限流', '/payment/transfers', 'POST', 60, 20, TRUE, 30, '站内转账是真实资金变动，限流用于降低异常高频转账。'),
    ('ADMIN_WRITE', '后台写操作限流', '*/admin/**', 'POST,PUT,DELETE,PATCH', 60, 120, TRUE, 40, '后台写操作受 RBAC 和审计保护，限流作为额外防护。');

INSERT INTO sensitive_operation_rules (operation_code, name, fund_password_required, google_auth_required, enabled, remark)
VALUES
    ('WITHDRAW', '用户提现', TRUE, FALSE, TRUE, '提现申请必须先校验资金密码，再冻结余额。'),
    ('TRANSFER', '站内转账', TRUE, FALSE, TRUE, '站内转账必须先校验资金密码，再执行双方钱包账变。'),
    ('CHANGE_LOGIN_PASSWORD', '修改登录密码', FALSE, FALSE, TRUE, '当前使用原登录密码校验；Google Auth 可作为后续适配边界。'),
    ('SET_FUND_PASSWORD', '设置资金密码', FALSE, FALSE, TRUE, '已有资金密码时必须校验旧资金密码。'),
    ('ADMIN_RESET_FUND_PASSWORD', '后台清空资金密码', FALSE, FALSE, TRUE, '后台敏感动作依赖 ADMIN、RBAC 和审计日志。');

INSERT INTO upload_security_policies (policy_code, name, max_file_size_mb, allowed_extensions, allowed_mime_types, enabled, remark)
VALUES
    ('DEFAULT_IMAGE', '默认图片上传策略', 5, 'jpg,jpeg,png,webp', 'image/jpeg,image/png,image/webp', TRUE, '当前项目多数凭证只保存图片 URL；后续如接入二进制上传，必须先走该策略校验大小、扩展名和 MIME。'),
    ('KYC_IMAGE', '实名资料图片策略', 8, 'jpg,jpeg,png,webp', 'image/jpeg,image/png,image/webp', TRUE, '实名资料图片体积允许略大，但仍限制为常见图片类型。');

INSERT INTO admin_permissions (code, name, module, path_pattern, methods, menu_path, sort_order)
VALUES
    ('risk:view', '风控配置查看', '风控管理', '/risk/admin/**', 'GET', '/admin/risk-controls', 200),
    ('risk:write', '风控配置维护', '风控管理', '/risk/admin/**', 'POST,PUT,DELETE', '/admin/risk-controls', 201);

INSERT INTO admin_role_permissions (role_id, permission_id)
SELECT role.id, permission.id
FROM admin_roles role
JOIN admin_permissions permission ON permission.code IN ('risk:view', 'risk:write')
WHERE role.code IN ('SUPER_ADMIN', 'FINANCE');