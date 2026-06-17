SET @column_exists = (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'users'
      AND COLUMN_NAME = 'member_group'
);
SET @ddl = IF(@column_exists = 0,
    'ALTER TABLE users ADD COLUMN member_group VARCHAR(64) NOT NULL DEFAULT ''默认'' COMMENT ''后台会员分组'' AFTER kyc_status',
    'DO 0'
);
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @column_exists = (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'users'
      AND COLUMN_NAME = 'language_code'
);
SET @ddl = IF(@column_exists = 0,
    'ALTER TABLE users ADD COLUMN language_code VARCHAR(16) NOT NULL DEFAULT ''zh-CN'' COMMENT ''会员语言偏好'' AFTER member_group',
    'DO 0'
);
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @column_exists = (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'users'
      AND COLUMN_NAME = 'withdraw_enabled'
);
SET @ddl = IF(@column_exists = 0,
    'ALTER TABLE users ADD COLUMN withdraw_enabled BOOLEAN NOT NULL DEFAULT TRUE COMMENT ''是否允许提现'' AFTER language_code',
    'DO 0'
);
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @column_exists = (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'users'
      AND COLUMN_NAME = 'task_enabled'
);
SET @ddl = IF(@column_exists = 0,
    'ALTER TABLE users ADD COLUMN task_enabled BOOLEAN NOT NULL DEFAULT TRUE COMMENT ''是否允许领取任务'' AFTER withdraw_enabled',
    'DO 0'
);
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @column_exists = (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'users'
      AND COLUMN_NAME = 'upgrade_rebate_enabled'
);
SET @ddl = IF(@column_exists = 0,
    'ALTER TABLE users ADD COLUMN upgrade_rebate_enabled BOOLEAN NOT NULL DEFAULT TRUE COMMENT ''是否允许返佣收益'' AFTER task_enabled',
    'DO 0'
);
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @column_exists = (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'users'
      AND COLUMN_NAME = 'invite_enabled'
);
SET @ddl = IF(@column_exists = 0,
    'ALTER TABLE users ADD COLUMN invite_enabled BOOLEAN NOT NULL DEFAULT TRUE COMMENT ''邀请码是否启用'' AFTER upgrade_rebate_enabled',
    'DO 0'
);
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

UPDATE admin_permissions
SET path_pattern = '/member/admin/members**', methods = 'GET', menu_path = '/admin/members'
WHERE code = 'member:view';

INSERT INTO admin_permissions (code, name, module, path_pattern, methods, menu_path, sort_order)
SELECT 'member:create', '会员新增', '会员管理', '/member/admin/members', 'POST', '/admin/members', 22
WHERE NOT EXISTS (SELECT 1 FROM admin_permissions WHERE code = 'member:create');

INSERT INTO admin_permissions (code, name, module, path_pattern, methods, menu_path, sort_order)
SELECT 'member:batch-control', '会员批量控制', '会员管理', '/member/admin/members/batch-controls', 'POST', '/admin/members', 23
WHERE NOT EXISTS (SELECT 1 FROM admin_permissions WHERE code = 'member:batch-control');

INSERT INTO admin_role_permissions (role_id, permission_id)
SELECT role.id, permission.id
FROM admin_roles role
JOIN admin_permissions permission ON permission.code IN ('member:create', 'member:batch-control')
WHERE role.code IN ('SUPER_ADMIN', 'OPERATIONS')
  AND NOT EXISTS (
      SELECT 1 FROM admin_role_permissions existing
      WHERE existing.role_id = role.id AND existing.permission_id = permission.id
  );