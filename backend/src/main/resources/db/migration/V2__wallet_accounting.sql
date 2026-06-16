CREATE TABLE recharge_orders (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '充值订单主键ID',
    order_no VARCHAR(64) NOT NULL UNIQUE COMMENT '充值订单号',
    user_id BIGINT NOT NULL COMMENT '充值用户ID',
    amount DECIMAL(24, 8) NOT NULL COMMENT '充值金额',
    currency VARCHAR(16) NOT NULL DEFAULT 'USDT' COMMENT '充值币种',
    network VARCHAR(32) NOT NULL COMMENT '充值网络',
    tx_hash VARCHAR(128) NULL COMMENT '链上交易哈希',
    status VARCHAR(32) NOT NULL DEFAULT 'PENDING' COMMENT '充值订单状态',
    remark VARCHAR(255) NULL COMMENT '用户备注',
    review_remark VARCHAR(255) NULL COMMENT '审核备注',
    reviewed_at DATETIME(6) NULL COMMENT '审核时间',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间',
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '更新时间',
    INDEX idx_recharge_orders_user_id (user_id),
    INDEX idx_recharge_orders_status (status),
    CONSTRAINT fk_recharge_order_user FOREIGN KEY (user_id) REFERENCES users(id)
) COMMENT='充值订单表';

CREATE TABLE withdraw_orders (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '提现订单主键ID',
    order_no VARCHAR(64) NOT NULL UNIQUE COMMENT '提现订单号',
    user_id BIGINT NOT NULL COMMENT '提现用户ID',
    amount DECIMAL(24, 8) NOT NULL COMMENT '提现金额',
    currency VARCHAR(16) NOT NULL DEFAULT 'USDT' COMMENT '提现币种',
    network VARCHAR(32) NOT NULL COMMENT '提现网络',
    address VARCHAR(192) NOT NULL COMMENT '提现地址',
    status VARCHAR(32) NOT NULL DEFAULT 'PENDING' COMMENT '提现订单状态',
    remark VARCHAR(255) NULL COMMENT '用户备注',
    review_remark VARCHAR(255) NULL COMMENT '审核备注',
    reviewed_at DATETIME(6) NULL COMMENT '审核时间',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间',
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '更新时间',
    INDEX idx_withdraw_orders_user_id (user_id),
    INDEX idx_withdraw_orders_status (status),
    CONSTRAINT fk_withdraw_order_user FOREIGN KEY (user_id) REFERENCES users(id)
) COMMENT='提现订单表';