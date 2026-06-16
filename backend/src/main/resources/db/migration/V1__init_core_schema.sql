CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户主键ID',
    account VARCHAR(64) NOT NULL UNIQUE COMMENT '登录账号',
    password_hash VARCHAR(255) NOT NULL COMMENT '登录密码哈希',
    invite_code VARCHAR(32) NOT NULL UNIQUE COMMENT '用户邀请码',
    parent_id BIGINT NULL COMMENT '邀请上级用户ID',
    status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE' COMMENT '用户账号状态',
    vip_level INT NOT NULL DEFAULT 0 COMMENT '当前VIP等级编号',
    kyc_status VARCHAR(32) NOT NULL DEFAULT 'UNVERIFIED' COMMENT '实名认证状态',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间',
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '更新时间',
    INDEX idx_users_parent_id (parent_id)
) COMMENT='用户基础信息表';

CREATE TABLE user_wallets (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '钱包主键ID',
    user_id BIGINT NOT NULL UNIQUE COMMENT '所属用户ID',
    currency VARCHAR(16) NOT NULL DEFAULT 'USDT' COMMENT '钱包币种',
    available_balance DECIMAL(24, 8) NOT NULL DEFAULT 0 COMMENT '可用余额',
    frozen_balance DECIMAL(24, 8) NOT NULL DEFAULT 0 COMMENT '冻结余额',
    version BIGINT NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间',
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '更新时间',
    CONSTRAINT fk_wallet_user FOREIGN KEY (user_id) REFERENCES users(id)
) COMMENT='用户钱包余额表';

CREATE TABLE wallet_ledgers (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '钱包流水主键ID',
    user_id BIGINT NOT NULL COMMENT '所属用户ID',
    wallet_id BIGINT NOT NULL COMMENT '关联钱包ID',
    biz_type VARCHAR(64) NOT NULL COMMENT '业务类型',
    biz_no VARCHAR(96) NOT NULL COMMENT '业务单号',
    direction VARCHAR(16) NOT NULL COMMENT '资金方向',
    amount DECIMAL(24, 8) NOT NULL COMMENT '变动金额',
    balance_after DECIMAL(24, 8) NOT NULL COMMENT '变动后可用余额',
    remark VARCHAR(255) NULL COMMENT '流水备注',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间',
    UNIQUE KEY uk_wallet_ledgers_biz (biz_type, biz_no),
    INDEX idx_wallet_ledgers_user_id (user_id),
    CONSTRAINT fk_ledger_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_ledger_wallet FOREIGN KEY (wallet_id) REFERENCES user_wallets(id)
) COMMENT='钱包账变流水表';

CREATE TABLE vip_levels (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'VIP等级主键ID',
    level_no INT NOT NULL UNIQUE COMMENT 'VIP等级编号',
    name VARCHAR(64) NOT NULL COMMENT 'VIP等级名称',
    price DECIMAL(24, 8) NOT NULL DEFAULT 0 COMMENT '购买或升级价格',
    daily_task_limit INT NOT NULL DEFAULT 0 COMMENT '每日可领取任务数',
    commission_rate DECIMAL(10, 6) NOT NULL DEFAULT 0 COMMENT '邀请返佣比例',
    enabled BOOLEAN NOT NULL DEFAULT TRUE COMMENT '是否启用',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间',
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '更新时间'
) COMMENT='VIP等级配置表';

CREATE TABLE tasks (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '任务主键ID',
    title VARCHAR(128) NOT NULL COMMENT '任务标题',
    description TEXT NULL COMMENT '任务说明',
    reward DECIMAL(24, 8) NOT NULL DEFAULT 0 COMMENT '任务基础奖励',
    required_vip_level INT NOT NULL DEFAULT 0 COMMENT '领取所需VIP等级',
    status VARCHAR(32) NOT NULL DEFAULT 'ENABLED' COMMENT '任务状态',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间',
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '更新时间',
    INDEX idx_tasks_status (status)
) COMMENT='普通任务配置表';

CREATE TABLE task_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '任务记录主键ID',
    user_id BIGINT NOT NULL COMMENT '领取用户ID',
    task_id BIGINT NOT NULL COMMENT '关联任务ID',
    status VARCHAR(32) NOT NULL DEFAULT 'CLAIMED' COMMENT '任务记录状态',
    reward DECIMAL(24, 8) NOT NULL DEFAULT 0 COMMENT '应发任务奖励',
    submitted_at DATETIME(6) NULL COMMENT '提交时间',
    reviewed_at DATETIME(6) NULL COMMENT '审核时间',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间',
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '更新时间',
    INDEX idx_task_records_user_id (user_id),
    INDEX idx_task_records_task_id (task_id),
    CONSTRAINT fk_task_record_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_task_record_task FOREIGN KEY (task_id) REFERENCES tasks(id)
) COMMENT='普通任务领取提交记录表';

CREATE TABLE system_configs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '系统配置主键ID',
    config_key VARCHAR(128) NOT NULL UNIQUE COMMENT '配置键',
    config_value TEXT NOT NULL COMMENT '配置值',
    description VARCHAR(255) NULL COMMENT '配置说明',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间',
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '更新时间'
) COMMENT='系统配置表';