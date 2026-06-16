CREATE TABLE checkin_configs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '签到配置主键ID',
    reward_amount DECIMAL(18, 2) NOT NULL DEFAULT 0.50 COMMENT '每日签到奖励金额',
    enabled BOOLEAN NOT NULL DEFAULT TRUE COMMENT '是否启用签到',
    description VARCHAR(255) NULL COMMENT '签到配置说明',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间',
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '更新时间'
) COMMENT='签到奖励配置表';

CREATE TABLE checkin_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '签到记录主键ID',
    user_id BIGINT NOT NULL COMMENT '签到用户ID',
    checkin_date DATE NOT NULL COMMENT '签到日期',
    reward_amount DECIMAL(18, 2) NOT NULL COMMENT '签到奖励金额',
    biz_no VARCHAR(64) NOT NULL UNIQUE COMMENT '签到奖励业务单号',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间',
    CONSTRAINT fk_checkin_records_user FOREIGN KEY (user_id) REFERENCES users(id),
    UNIQUE KEY uk_checkin_records_user_date (user_id, checkin_date),
    INDEX idx_checkin_records_date (checkin_date),
    INDEX idx_checkin_records_user_id (user_id)
) COMMENT='用户签到记录表';

INSERT INTO checkin_configs (reward_amount, enabled, description)
VALUES (0.50, TRUE, '每日签到固定奖励，签到成功后直接进入用户可用余额。');

INSERT INTO admin_permissions (code, name, module, path_pattern, methods, menu_path, sort_order)
VALUES
    ('checkin:view', '签到配置查看', '签到管理', '/checkins/admin/**', 'GET', '/admin/checkins', 110),
    ('checkin:write', '签到配置维护', '签到管理', '/checkins/admin/**', 'POST,PUT', '/admin/checkins', 111);

INSERT INTO admin_role_permissions (role_id, permission_id)
SELECT role.id, permission.id
FROM admin_roles role
JOIN admin_permissions permission ON permission.code IN ('checkin:view', 'checkin:write')
WHERE role.code IN ('SUPER_ADMIN', 'OPERATIONS');