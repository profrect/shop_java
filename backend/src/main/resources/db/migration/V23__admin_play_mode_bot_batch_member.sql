INSERT INTO system_configs (config_key, config_value, description)
SELECT 'system_play_mode', 'VIP_TASK', '系统玩法：升级 VIP 做任务或投资项目'
WHERE NOT EXISTS (SELECT 1 FROM system_configs WHERE config_key = 'system_play_mode');

CREATE TABLE IF NOT EXISTS bot_configs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '机器人主键ID',
    name VARCHAR(128) NOT NULL COMMENT '机器人名称',
    username VARCHAR(128) NULL COMMENT '机器人用户名',
    token VARCHAR(512) NOT NULL COMMENT '机器人Token',
    webhook_url VARCHAR(512) NULL COMMENT '机器人Webhook地址',
    description TEXT NULL COMMENT '机器人简介',
    remark VARCHAR(500) NULL COMMENT '后台备注',
    enabled BOOLEAN NOT NULL DEFAULT TRUE COMMENT '是否启用',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间',
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '更新时间',
    INDEX idx_bot_configs_enabled (enabled),
    INDEX idx_bot_configs_created_at (created_at)
) COMMENT='机器人配置表';

CREATE TABLE IF NOT EXISTS bot_auto_replies (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '自动回复主键ID',
    bot_id BIGINT NULL COMMENT '关联机器人ID',
    keyword VARCHAR(128) NOT NULL COMMENT '触发关键词',
    image_url VARCHAR(512) NULL COMMENT '回复图片地址',
    reply_content TEXT NULL COMMENT '回复内容',
    sort_order INT NOT NULL DEFAULT 0 COMMENT '排序值',
    enabled BOOLEAN NOT NULL DEFAULT TRUE COMMENT '是否启用',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间',
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '更新时间',
    CONSTRAINT fk_bot_auto_replies_bot FOREIGN KEY (bot_id) REFERENCES bot_configs(id),
    INDEX idx_bot_auto_replies_bot_id (bot_id),
    INDEX idx_bot_auto_replies_enabled_sort (enabled, sort_order, id)
) COMMENT='机器人自动回复规则表';

INSERT INTO admin_permissions (code, name, module, path_pattern, methods, menu_path, sort_order)
SELECT 'member:batch-vip', '会员批量等级调整', '会员管理', '/member/admin/members/batch-vip', 'POST', '/admin/members', 22
WHERE NOT EXISTS (SELECT 1 FROM admin_permissions WHERE code = 'member:batch-vip');

INSERT INTO admin_permissions (code, name, module, path_pattern, methods, menu_path, sort_order)
SELECT 'bot:view', '机器人配置查看', '机器人配置', '/bots/admin/**', 'GET', '/admin/bots', 75
WHERE NOT EXISTS (SELECT 1 FROM admin_permissions WHERE code = 'bot:view');

INSERT INTO admin_permissions (code, name, module, path_pattern, methods, menu_path, sort_order)
SELECT 'bot:write', '机器人配置维护', '机器人配置', '/bots/admin/**', 'POST,PUT,DELETE', '/admin/bots', 76
WHERE NOT EXISTS (SELECT 1 FROM admin_permissions WHERE code = 'bot:write');

INSERT INTO admin_role_permissions (role_id, permission_id)
SELECT role.id, permission.id
FROM admin_roles role
JOIN admin_permissions permission ON permission.code IN ('member:batch-vip', 'bot:view', 'bot:write')
WHERE role.code = 'SUPER_ADMIN'
  AND NOT EXISTS (
      SELECT 1 FROM admin_role_permissions existing
      WHERE existing.role_id = role.id AND existing.permission_id = permission.id
  );

INSERT INTO admin_role_permissions (role_id, permission_id)
SELECT role.id, permission.id
FROM admin_roles role
JOIN admin_permissions permission ON permission.code IN ('member:batch-vip', 'bot:view', 'bot:write')
WHERE role.code = 'OPERATIONS'
  AND NOT EXISTS (
      SELECT 1 FROM admin_role_permissions existing
      WHERE existing.role_id = role.id AND existing.permission_id = permission.id
  );