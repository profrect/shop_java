CREATE TABLE notification_popups (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '弹窗主键ID',
    title VARCHAR(128) NOT NULL COMMENT '弹窗标题',
    content TEXT NOT NULL COMMENT '弹窗内容',
    sort_order INT NOT NULL DEFAULT 0 COMMENT '排序值',
    enabled BOOLEAN NOT NULL DEFAULT TRUE COMMENT '是否启用',
    start_at DATETIME(6) NULL COMMENT '开始展示时间',
    end_at DATETIME(6) NULL COMMENT '结束展示时间',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间',
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '更新时间',
    INDEX idx_notification_popups_enabled_time (enabled, start_at, end_at),
    INDEX idx_notification_popups_sort (sort_order, id)
) COMMENT='公告弹窗配置表';

CREATE TABLE station_messages (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '站内信主键ID',
    target_type VARCHAR(32) NOT NULL DEFAULT 'ALL' COMMENT '发送目标类型',
    recipient_user_id BIGINT NULL COMMENT '指定接收用户ID',
    target_vip_level INT NULL COMMENT '目标VIP等级',
    target_role VARCHAR(32) NULL COMMENT '目标用户角色',
    title VARCHAR(128) NOT NULL COMMENT '站内信标题',
    content TEXT NOT NULL COMMENT '站内信内容',
    created_by BIGINT NOT NULL COMMENT '创建管理员ID',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间',
    INDEX idx_station_messages_target_created (target_type, target_vip_level, target_role, created_at),
    INDEX idx_station_messages_recipient_created (recipient_user_id, created_at),
    CONSTRAINT fk_station_messages_creator FOREIGN KEY (created_by) REFERENCES users(id),
    CONSTRAINT fk_station_messages_recipient FOREIGN KEY (recipient_user_id) REFERENCES users(id)
) COMMENT='站内信消息表';

CREATE TABLE station_message_reads (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '站内信已读记录主键ID',
    message_id BIGINT NOT NULL COMMENT '站内信消息ID',
    user_id BIGINT NOT NULL COMMENT '已读用户ID',
    read_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '读取时间',
    UNIQUE KEY uk_station_message_reads_message_user (message_id, user_id),
    INDEX idx_station_message_reads_user (user_id),
    CONSTRAINT fk_station_message_reads_message FOREIGN KEY (message_id) REFERENCES station_messages(id),
    CONSTRAINT fk_station_message_reads_user FOREIGN KEY (user_id) REFERENCES users(id)
) COMMENT='站内信已读状态表';

INSERT INTO notification_popups (title, content, sort_order, enabled)
VALUES ('欢迎进入任务商城', '请优先完成实名认证并核对钱包账变，任务收益、分享奖励和抽奖奖励均以钱包流水为准。', 10, TRUE);

INSERT INTO admin_permissions (code, name, module, path_pattern, methods, menu_path, sort_order)
VALUES
    ('notification:view', '消息通知查看', '消息通知', '/notifications/admin/**', 'GET', '/admin/notifications', 150),
    ('notification:write', '消息通知维护', '消息通知', '/notifications/admin/**', 'POST,PUT,DELETE', '/admin/notifications', 151);

INSERT INTO admin_role_permissions (role_id, permission_id)
SELECT role.id, permission.id
FROM admin_roles role
JOIN admin_permissions permission ON permission.code IN ('notification:view', 'notification:write')
WHERE role.code IN ('SUPER_ADMIN', 'OPERATIONS', 'FINANCE');