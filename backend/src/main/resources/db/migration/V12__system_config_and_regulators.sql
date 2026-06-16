CREATE TABLE system_configs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '系统配置主键ID',
    config_key VARCHAR(96) NOT NULL UNIQUE COMMENT '配置键',
    config_value TEXT NULL COMMENT '配置值',
    description VARCHAR(255) NULL COMMENT '配置说明',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间',
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '更新时间',
    INDEX idx_system_configs_key (config_key)
) COMMENT='系统配置表';

CREATE TABLE regulatory_agencies (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '监管机构主键ID',
    name VARCHAR(128) NOT NULL COMMENT '机构名称',
    description VARCHAR(500) NULL COMMENT '机构说明',
    logo_url VARCHAR(512) NULL COMMENT '机构Logo地址',
    website_url VARCHAR(512) NULL COMMENT '机构官网地址',
    sort_order INT NOT NULL DEFAULT 0 COMMENT '排序值',
    enabled BOOLEAN NOT NULL DEFAULT TRUE COMMENT '是否启用',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间',
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '更新时间',
    INDEX idx_regulatory_agencies_enabled_sort (enabled, sort_order)
) COMMENT='监管机构展示配置表';

INSERT INTO system_configs (config_key, config_value, description)
VALUES
    ('site_name', '任务商城', '前台站点名称'),
    ('site_logo_url', NULL, '前台站点 Logo 地址'),
    ('customer_service_url', NULL, '在线客服或社群入口'),
    ('company_name', 'Task Mall', '公司或平台主体名称'),
    ('company_address', NULL, '公司地址或运营主体说明'),
    ('company_email', NULL, '联系邮箱'),
    ('company_intro', '平台围绕任务、会员、钱包和团队返佣构建完整运营闭环。', '公司简介摘要'),
    ('copyright_text', '© Task Mall', '页脚版权信息'),
    ('agreement_article_id', NULL, '用户协议文章 ID'),
    ('privacy_article_id', NULL, '隐私协议文章 ID'),
    ('about_article_id', NULL, '公司简介文章 ID');

INSERT INTO regulatory_agencies (name, description, logo_url, website_url, sort_order, enabled)
VALUES
    ('合规信息中心', '用于展示平台监管、合规和风控说明，可在后台替换为实际机构信息。', NULL, NULL, 10, TRUE),
    ('资金安全说明', '用于说明充值、提现、冻结和审核等资金安全边界。', NULL, NULL, 20, TRUE);