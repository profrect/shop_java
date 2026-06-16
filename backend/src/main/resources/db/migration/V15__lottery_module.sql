CREATE TABLE lottery_configs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '抽奖配置主键ID',
    daily_draw_limit INT NOT NULL DEFAULT 1 COMMENT '每日抽奖次数限制',
    enabled BOOLEAN NOT NULL DEFAULT TRUE COMMENT '是否启用抽奖',
    description VARCHAR(500) NULL COMMENT '抽奖配置说明',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间',
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '更新时间'
) COMMENT='抽奖基础配置表';

CREATE TABLE lottery_prizes (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '奖品主键ID',
    name VARCHAR(128) NOT NULL COMMENT '奖品名称',
    description VARCHAR(500) NULL COMMENT '奖品说明',
    prize_type VARCHAR(32) NOT NULL DEFAULT 'BALANCE' COMMENT '奖品类型',
    amount DECIMAL(24, 8) NOT NULL DEFAULT 0.00000000 COMMENT '余额类奖品金额',
    weight INT NOT NULL DEFAULT 1 COMMENT '随机权重',
    stock INT NOT NULL DEFAULT 0 COMMENT '奖品库存数量',
    enabled BOOLEAN NOT NULL DEFAULT TRUE COMMENT '是否启用',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间',
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '更新时间',
    INDEX idx_lottery_prizes_enabled (enabled),
    INDEX idx_lottery_prizes_weight (weight)
) COMMENT='抽奖奖品配置表';

CREATE TABLE lottery_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '抽奖记录主键ID',
    user_id BIGINT NOT NULL COMMENT '抽奖用户ID',
    prize_id BIGINT NOT NULL COMMENT '中奖奖品ID',
    prize_name VARCHAR(128) NOT NULL COMMENT '中奖奖品名称快照',
    prize_type VARCHAR(32) NOT NULL COMMENT '中奖奖品类型快照',
    amount DECIMAL(24, 8) NOT NULL DEFAULT 0.00000000 COMMENT '中奖金额快照',
    biz_no VARCHAR(64) NOT NULL UNIQUE COMMENT '余额奖品入账业务单号',
    specified BOOLEAN NOT NULL DEFAULT FALSE COMMENT '是否后台指定中奖',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间',
    CONSTRAINT fk_lottery_records_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_lottery_records_prize FOREIGN KEY (prize_id) REFERENCES lottery_prizes(id),
    INDEX idx_lottery_records_user_id (user_id),
    INDEX idx_lottery_records_created_at (created_at)
) COMMENT='用户抽奖记录表';

CREATE TABLE lottery_designated_prizes (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '指定中奖主键ID',
    user_id BIGINT NOT NULL COMMENT '指定中奖用户ID',
    prize_id BIGINT NOT NULL COMMENT '指定奖品ID',
    used BOOLEAN NOT NULL DEFAULT FALSE COMMENT '是否已使用',
    used_record_id BIGINT NULL COMMENT '使用后的抽奖记录ID',
    remark VARCHAR(500) NULL COMMENT '指定中奖备注',
    created_by BIGINT NOT NULL COMMENT '创建管理员ID',
    used_at DATETIME(6) NULL COMMENT '使用时间',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间',
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '更新时间',
    CONSTRAINT fk_lottery_designated_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_lottery_designated_prize FOREIGN KEY (prize_id) REFERENCES lottery_prizes(id),
    INDEX idx_lottery_designated_user_used (user_id, used),
    INDEX idx_lottery_designated_created_at (created_at)
) COMMENT='后台指定中奖配置表';

INSERT INTO lottery_configs (daily_draw_limit, enabled, description)
VALUES (1, TRUE, '每日免费抽奖，余额类奖品中奖后直接进入用户可用余额。');

INSERT INTO lottery_prizes (name, description, prize_type, amount, weight, stock, enabled)
VALUES
    ('0.5 USDT 奖励', '小额余额奖励，中奖后自动入账。', 'BALANCE', 0.50000000, 60, 0, TRUE),
    ('1 USDT 奖励', '标准余额奖励，中奖后自动入账。', 'BALANCE', 1.00000000, 30, 0, TRUE),
    ('谢谢参与', '未中奖占位奖品，只记录抽奖结果。', 'NONE', 0.00000000, 10, 0, TRUE);

INSERT INTO admin_permissions (code, name, module, path_pattern, methods, menu_path, sort_order)
VALUES
    ('lottery:view', '抽奖配置查看', '抽奖管理', '/lottery/admin/**', 'GET', '/admin/lottery', 130),
    ('lottery:write', '抽奖配置维护', '抽奖管理', '/lottery/admin/**', 'POST,PUT', '/admin/lottery', 131);

INSERT INTO admin_role_permissions (role_id, permission_id)
SELECT role.id, permission.id
FROM admin_roles role
JOIN admin_permissions permission ON permission.code IN ('lottery:view', 'lottery:write')
WHERE role.code IN ('SUPER_ADMIN', 'OPERATIONS');