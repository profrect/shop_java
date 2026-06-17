SET @column_exists = (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'task_products'
      AND COLUMN_NAME = 'investment_days'
);
SET @ddl = IF(@column_exists = 0,
    'ALTER TABLE task_products ADD COLUMN investment_days INT NOT NULL DEFAULT 1 COMMENT ''投资项目展示周期天数''',
    'DO 0'
);
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @column_exists = (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'task_products'
      AND COLUMN_NAME = 'daily_yield_rate'
);
SET @ddl = IF(@column_exists = 0,
    'ALTER TABLE task_products ADD COLUMN daily_yield_rate DECIMAL(12, 4) NOT NULL DEFAULT 0.0000 COMMENT ''投资项目展示每日收益率百分比''',
    'DO 0'
);
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @column_exists = (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'task_products'
      AND COLUMN_NAME = 'yield_type'
);
SET @ddl = IF(@column_exists = 0,
    'ALTER TABLE task_products ADD COLUMN yield_type VARCHAR(32) NOT NULL DEFAULT ''FIXED'' COMMENT ''投资项目收益展示类型''',
    'DO 0'
);
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @column_exists = (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'task_products'
      AND COLUMN_NAME = 'sales_status'
);
SET @ddl = IF(@column_exists = 0,
    'ALTER TABLE task_products ADD COLUMN sales_status VARCHAR(32) NOT NULL DEFAULT ''ON_SALE'' COMMENT ''销售状态''',
    'DO 0'
);
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @column_exists = (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'task_products'
      AND COLUMN_NAME = 'dividend_type'
);
SET @ddl = IF(@column_exists = 0,
    'ALTER TABLE task_products ADD COLUMN dividend_type VARCHAR(32) NOT NULL DEFAULT ''AFTER_REVIEW'' COMMENT ''派息展示类型''',
    'DO 0'
);
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @column_exists = (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'task_products'
      AND COLUMN_NAME = 'dividend_time'
);
SET @ddl = IF(@column_exists = 0,
    'ALTER TABLE task_products ADD COLUMN dividend_time VARCHAR(64) NULL COMMENT ''派息时间展示''',
    'DO 0'
);
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @column_exists = (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'task_products'
      AND COLUMN_NAME = 'immediate_dividend'
);
SET @ddl = IF(@column_exists = 0,
    'ALTER TABLE task_products ADD COLUMN immediate_dividend BOOLEAN NOT NULL DEFAULT FALSE COMMENT ''是否展示立马派息''',
    'DO 0'
);
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @column_exists = (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'task_products'
      AND COLUMN_NAME = 'bonus_amount'
);
SET @ddl = IF(@column_exists = 0,
    'ALTER TABLE task_products ADD COLUMN bonus_amount DECIMAL(24, 8) NOT NULL DEFAULT 0.00000000 COMMENT ''赠送金额展示''',
    'DO 0'
);
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @column_exists = (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'task_products'
      AND COLUMN_NAME = 'max_invest_amount'
);
SET @ddl = IF(@column_exists = 0,
    'ALTER TABLE task_products ADD COLUMN max_invest_amount DECIMAL(24, 8) NOT NULL DEFAULT 0.00000000 COMMENT ''最大投资金额展示''',
    'DO 0'
);
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @column_exists = (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'task_products'
      AND COLUMN_NAME = 'purchased_progress'
);
SET @ddl = IF(@column_exists = 0,
    'ALTER TABLE task_products ADD COLUMN purchased_progress INT NOT NULL DEFAULT 0 COMMENT ''已购买进度展示百分比''',
    'DO 0'
);
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @column_exists = (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'task_products'
      AND COLUMN_NAME = 'original_price'
);
SET @ddl = IF(@column_exists = 0,
    'ALTER TABLE task_products ADD COLUMN original_price DECIMAL(24, 8) NOT NULL DEFAULT 0.00000000 COMMENT ''原价展示''',
    'DO 0'
);
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @column_exists = (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'task_products'
      AND COLUMN_NAME = 'product_type'
);
SET @ddl = IF(@column_exists = 0,
    'ALTER TABLE task_products ADD COLUMN product_type VARCHAR(32) NOT NULL DEFAULT ''INVESTMENT'' COMMENT ''产品类型展示''',
    'DO 0'
);
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @column_exists = (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'task_products'
      AND COLUMN_NAME = 'investment_note'
);
SET @ddl = IF(@column_exists = 0,
    'ALTER TABLE task_products ADD COLUMN investment_note VARCHAR(1000) NULL COMMENT ''投资说明展示''',
    'DO 0'
);
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

INSERT INTO system_configs (config_key, config_value, description)
SELECT config_key, config_value, description
FROM (
    SELECT 'currency_unit' AS config_key, 'USDT' AS config_value, '系统货币单位' AS description UNION ALL
    SELECT 'currency_symbol', '$', '系统货币符号' UNION ALL
    SELECT 'currency_decimal_places', '8', '货币小数显示位数' UNION ALL
    SELECT 'home_login_required', 'false', '首页是否需要登录' UNION ALL
    SELECT 'home_proxy_button_enabled', 'true', '首页代理合作按钮' UNION ALL
    SELECT 'home_invite_button_enabled', 'true', '首页邀请朋友按钮' UNION ALL
    SELECT 'home_force_notice_enabled', 'false', '首页强制弹窗公告' UNION ALL
    SELECT 'home_video_enabled', 'false', '首页是否展示视频' UNION ALL
    SELECT 'home_video_url', '', '首页视频地址' UNION ALL
    SELECT 'whitepaper_url', '', '白皮书地址' UNION ALL
    SELECT 'download_page_enabled', 'false', '是否显示下载页' UNION ALL
    SELECT 'announcement_frequency', 'once_per_day', '系统公告频率' UNION ALL
    SELECT 'withdraw_enabled', 'true', '提现开关' UNION ALL
    SELECT 'withdraw_min_amount', '0', '最小提现金额' UNION ALL
    SELECT 'withdraw_max_amount', '0', '最大提现金额，0 表示不限' UNION ALL
    SELECT 'withdraw_fee_percent', '0', '提现手续费百分比' UNION ALL
    SELECT 'withdraw_fee_fixed', '0', '提现固定手续费' UNION ALL
    SELECT 'withdraw_daily_count', '0', '每日提现次数限制，0 表示不限' UNION ALL
    SELECT 'auto_withdraw_enabled', 'false', '自动出款开关' UNION ALL
    SELECT 'withdraw_account_type', 'USDT', '出款账户类型' UNION ALL
    SELECT 'withdraw_account_address', '', '出款账户地址' UNION ALL
    SELECT 'recharge_bonus_enabled', 'false', '充值赠送开关' UNION ALL
    SELECT 'first_recharge_bonus_percent', '0', '首充赠送百分比' UNION ALL
    SELECT 'again_recharge_bonus_percent', '0', '复充赠送百分比' UNION ALL
    SELECT 'team_recharge_bonus_percent', '0', '团队充值奖励百分比' UNION ALL
    SELECT 'investment_yield_display_type', 'DAILY_RATE', '投资收益率显示类型' UNION ALL
    SELECT 'investment_dividend_display_type', 'AFTER_REVIEW', '投资派息显示类型' UNION ALL
    SELECT 'salesmartly_src_url', '', 'Salesmartly 聊天插件地址' UNION ALL
    SELECT 'floating_service_icon_url', '', '悬浮客服图标地址' UNION ALL
    SELECT 'register_message_enabled', 'false', '注册站内信开关' UNION ALL
    SELECT 'domain_complaint_guide_url', '', '域名申诉教程地址'
) seeded
WHERE NOT EXISTS (SELECT 1 FROM system_configs existing WHERE existing.config_key = seeded.config_key);

UPDATE system_configs
SET config_value = ''
WHERE config_value IS NULL;

INSERT INTO admin_permissions (code, name, module, path_pattern, methods, menu_path, sort_order)
SELECT 'investment:view', '投资产品查看', '投资产品', '/task-center/admin/products/**', 'GET', '/admin/investments', 183
WHERE NOT EXISTS (SELECT 1 FROM admin_permissions WHERE code = 'investment:view');

INSERT INTO admin_permissions (code, name, module, path_pattern, methods, menu_path, sort_order)
SELECT 'investment:write', '投资产品维护', '投资产品', '/task-center/admin/products/**', 'POST,PUT', '/admin/investments', 184
WHERE NOT EXISTS (SELECT 1 FROM admin_permissions WHERE code = 'investment:write');

UPDATE admin_permissions
SET name = '投资产品查看', module = '投资产品', path_pattern = '/task-center/admin/products/**', methods = 'GET', menu_path = '/admin/investments', sort_order = 183
WHERE code = 'investment:view';

UPDATE admin_permissions
SET name = '投资产品维护', module = '投资产品', path_pattern = '/task-center/admin/products/**', methods = 'POST,PUT', menu_path = '/admin/investments', sort_order = 184
WHERE code = 'investment:write';

INSERT INTO admin_permissions (code, name, module, path_pattern, methods, menu_path, sort_order)
SELECT 'member-ops:view', '会员运营查看', '会员运营', '/member/admin/ops/**', 'GET', '/admin/member-ops', 23
WHERE NOT EXISTS (SELECT 1 FROM admin_permissions WHERE code = 'member-ops:view');

UPDATE admin_permissions
SET name = '会员运营查看', module = '会员运营', path_pattern = '/member/admin/ops/**', methods = 'GET', menu_path = '/admin/member-ops', sort_order = 23
WHERE code = 'member-ops:view';

INSERT INTO admin_role_permissions (role_id, permission_id)
SELECT role.id, permission.id
FROM admin_roles role
JOIN admin_permissions permission ON permission.code IN ('investment:view', 'investment:write', 'member-ops:view')
WHERE role.code IN ('SUPER_ADMIN', 'OPERATIONS')
  AND NOT EXISTS (
      SELECT 1 FROM admin_role_permissions existing
      WHERE existing.role_id = role.id AND existing.permission_id = permission.id
  );