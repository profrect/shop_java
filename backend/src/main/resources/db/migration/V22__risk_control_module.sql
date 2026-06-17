CREATE TABLE risk_ip_rules (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'IP规则主键ID',
    rule_type VARCHAR(32) NOT NULL COMMENT '规则类型',
    scope VARCHAR(32) NOT NULL DEFAULT 'ALL' COMMENT '规则作用范围',
    ip_pattern VARCHAR(128) NOT NULL COMMENT 'IP匹配表达式',
    enabled BOOLEAN NOT NULL DEFAULT TRUE COMMENT '是否启用',
    remark VARCHAR(500) NULL COMMENT '规则备注',
    created_by BIGINT NULL COMMENT '创建管理员ID',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间',
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '更新时间',
    INDEX idx_risk_ip_rules_enabled_scope (enabled, scope),
    INDEX idx_risk_ip_rules_pattern (ip_pattern)
) COMMENT='风控IP黑白名单规则表';

CREATE TABLE risk_rate_limit_rules (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '限流规则主键ID',
    rule_code VARCHAR(64) NOT NULL UNIQUE COMMENT '限流规则编码',
    name VARCHAR(128) NOT NULL COMMENT '限流规则名称',
    path_pattern VARCHAR(256) NOT NULL COMMENT '接口路径匹配规则',
    methods VARCHAR(128) NOT NULL DEFAULT '*' COMMENT '请求方法匹配规则',
    window_seconds INT NOT NULL DEFAULT 60 COMMENT '限流窗口秒数',
    max_requests INT NOT NULL DEFAULT 60 COMMENT '窗口内最大请求数',
    enabled BOOLEAN NOT NULL DEFAULT TRUE COMMENT '是否启用',
    sort_order INT NOT NULL DEFAULT 0 COMMENT '排序值',
    remark VARCHAR(500) NULL COMMENT '规则备注',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间',
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '更新时间',
    INDEX idx_risk_rate_limit_rules_enabled_sort (enabled, sort_order, id)
) COMMENT='接口限流规则表';

CREATE TABLE sensitive_operation_rules (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '敏感操作规则主键ID',
    operation_code VARCHAR(64) NOT NULL UNIQUE COMMENT '敏感操作编码',
    name VARCHAR(128) NOT NULL COMMENT '敏感操作名称',
    fund_password_required BOOLEAN NOT NULL DEFAULT FALSE COMMENT '是否需要资金密码',
    google_auth_required BOOLEAN NOT NULL DEFAULT FALSE COMMENT '是否需要Google Auth',
    enabled BOOLEAN NOT NULL DEFAULT TRUE COMMENT '是否启用',
    remark VARCHAR(500) NULL COMMENT '规则备注',
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '更新时间'
) COMMENT='敏感操作二次校验规则表';

CREATE TABLE cloudflare_firewall_rules (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'Cloudflare防火墙规则主键ID',
    rule_type VARCHAR(32) NOT NULL COMMENT '规则类型',
    target_type VARCHAR(32) NOT NULL COMMENT '目标类型',
    target_value VARCHAR(128) NOT NULL COMMENT '目标值',
    enabled BOOLEAN NOT NULL DEFAULT TRUE COMMENT '是否启用',
    cloudflare_sync_enabled BOOLEAN NOT NULL DEFAULT FALSE COMMENT '是否启用Cloudflare同步',
    external_rule_id VARCHAR(128) NULL COMMENT '外部规则ID',
    sync_status VARCHAR(64) NOT NULL DEFAULT 'LOCAL_ONLY' COMMENT '同步状态',
    remark VARCHAR(500) NULL COMMENT '规则备注',
    created_by BIGINT NULL COMMENT '创建管理员ID',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间',
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '更新时间',
    INDEX idx_cloudflare_firewall_rules_enabled (enabled),
    INDEX idx_cloudflare_firewall_rules_target (target_type, target_value)
) COMMENT='Cloudflare防火墙本地规则表';

CREATE TABLE upload_security_policies (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '上传安全策略主键ID',
    policy_code VARCHAR(64) NOT NULL UNIQUE COMMENT '策略编码',
    name VARCHAR(128) NOT NULL COMMENT '策略名称',
    max_file_size_mb INT NOT NULL DEFAULT 5 COMMENT '最大文件大小MB',
    allowed_extensions VARCHAR(500) NOT NULL COMMENT '允许的文件扩展名',
    allowed_mime_types VARCHAR(1000) NOT NULL COMMENT '允许的MIME类型',
    enabled BOOLEAN NOT NULL DEFAULT TRUE COMMENT '是否启用',
    remark VARCHAR(500) NULL COMMENT '策略备注',
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '更新时间'
) COMMENT='上传安全策略表';

CREATE TABLE risk_events (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '风控事件主键ID',
    event_type VARCHAR(64) NOT NULL COMMENT '事件类型',
    decision VARCHAR(32) NOT NULL COMMENT '风控决策',
    ip_address VARCHAR(64) NULL COMMENT '触发IP地址',
    user_id BIGINT NULL COMMENT '触发用户ID',
    account VARCHAR(64) NULL COMMENT '触发账号',
    method VARCHAR(16) NULL COMMENT '请求方法',
    path VARCHAR(512) NULL COMMENT '请求路径',
    rule_id BIGINT NULL COMMENT '命中规则ID',
    rule_code VARCHAR(64) NULL COMMENT '命中规则编码',
    message VARCHAR(500) NULL COMMENT '事件说明',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间',
    INDEX idx_risk_events_created_at (created_at),
    INDEX idx_risk_events_ip (ip_address),
    INDEX idx_risk_events_user_id (user_id),
    INDEX idx_risk_events_type_decision (event_type, decision)
) COMMENT='风控事件记录表';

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