CREATE TABLE payment_channels (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '支付通道主键ID',
    channel_code VARCHAR(64) NOT NULL UNIQUE COMMENT '通道编码',
    name VARCHAR(128) NOT NULL COMMENT '通道名称',
    currency VARCHAR(16) NOT NULL DEFAULT 'USDT' COMMENT '币种',
    network VARCHAR(32) NOT NULL COMMENT '链网络',
    deposit_address VARCHAR(192) NULL COMMENT '充值收款地址',
    collection_address VARCHAR(192) NULL COMMENT '归集目标地址',
    withdraw_enabled BOOLEAN NOT NULL DEFAULT TRUE COMMENT '是否启用提现',
    recharge_enabled BOOLEAN NOT NULL DEFAULT TRUE COMMENT '是否启用充值',
    auto_callback_enabled BOOLEAN NOT NULL DEFAULT FALSE COMMENT '是否启用自动回调',
    auto_withdraw_enabled BOOLEAN NOT NULL DEFAULT FALSE COMMENT '是否启用自动提现',
    min_recharge_amount DECIMAL(24, 8) NOT NULL DEFAULT 0.00000000 COMMENT '最低充值金额',
    min_withdraw_amount DECIMAL(24, 8) NOT NULL DEFAULT 0.00000000 COMMENT '最低提现金额',
    withdraw_fee DECIMAL(24, 8) NOT NULL DEFAULT 0.00000000 COMMENT '提现手续费',
    sort_order INT NOT NULL DEFAULT 0 COMMENT '排序值',
    enabled BOOLEAN NOT NULL DEFAULT TRUE COMMENT '是否启用通道',
    remark VARCHAR(500) NULL COMMENT '通道备注',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间',
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '更新时间',
    INDEX idx_payment_channels_enabled_sort (enabled, sort_order, id),
    INDEX idx_payment_channels_network (network)
) COMMENT='支付通道配置表';

CREATE TABLE transfer_orders (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '站内转账订单主键ID',
    order_no VARCHAR(64) NOT NULL UNIQUE COMMENT '站内转账订单号',
    from_user_id BIGINT NOT NULL COMMENT '转出用户ID',
    to_user_id BIGINT NOT NULL COMMENT '转入用户ID',
    amount DECIMAL(24, 8) NOT NULL COMMENT '转账金额',
    currency VARCHAR(16) NOT NULL DEFAULT 'USDT' COMMENT '转账币种',
    status VARCHAR(32) NOT NULL DEFAULT 'COMPLETED' COMMENT '转账订单状态',
    remark VARCHAR(255) NULL COMMENT '转账备注',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间',
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '更新时间',
    CONSTRAINT fk_transfer_orders_from_user FOREIGN KEY (from_user_id) REFERENCES users(id),
    CONSTRAINT fk_transfer_orders_to_user FOREIGN KEY (to_user_id) REFERENCES users(id),
    INDEX idx_transfer_orders_from_user_id (from_user_id, id),
    INDEX idx_transfer_orders_to_user_id (to_user_id, id),
    INDEX idx_transfer_orders_status (status)
) COMMENT='站内转账订单表';

CREATE TABLE payment_orders (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '支付订单主键ID',
    order_no VARCHAR(64) NOT NULL UNIQUE COMMENT '支付订单号',
    user_id BIGINT NOT NULL COMMENT '下单用户ID',
    channel_id BIGINT NOT NULL COMMENT '支付通道ID',
    order_type VARCHAR(32) NOT NULL COMMENT '订单类型',
    amount DECIMAL(24, 8) NOT NULL COMMENT '订单金额',
    currency VARCHAR(16) NOT NULL DEFAULT 'USDT' COMMENT '订单币种',
    network VARCHAR(32) NOT NULL COMMENT '链网络',
    address VARCHAR(192) NULL COMMENT '收付地址',
    tx_hash VARCHAR(128) NULL COMMENT '链上交易哈希',
    status VARCHAR(32) NOT NULL DEFAULT 'PENDING' COMMENT '支付订单状态',
    adapter_status VARCHAR(64) NULL COMMENT '外部适配器状态',
    callback_payload TEXT NULL COMMENT '回调原始内容',
    remark VARCHAR(500) NULL COMMENT '订单备注',
    reviewed_at DATETIME(6) NULL COMMENT '审核或确认时间',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间',
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '更新时间',
    CONSTRAINT fk_payment_orders_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_payment_orders_channel FOREIGN KEY (channel_id) REFERENCES payment_channels(id),
    INDEX idx_payment_orders_user_id (user_id, id),
    INDEX idx_payment_orders_channel_id (channel_id),
    INDEX idx_payment_orders_status (status),
    INDEX idx_payment_orders_type_status (order_type, status)
) COMMENT='支付订单审计表';

CREATE TABLE collection_orders (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '归集订单主键ID',
    order_no VARCHAR(64) NOT NULL UNIQUE COMMENT '归集订单号',
    channel_id BIGINT NOT NULL COMMENT '支付通道ID',
    source_address VARCHAR(192) NOT NULL COMMENT '来源地址',
    target_address VARCHAR(192) NOT NULL COMMENT '目标归集地址',
    amount DECIMAL(24, 8) NOT NULL COMMENT '归集金额',
    currency VARCHAR(16) NOT NULL DEFAULT 'USDT' COMMENT '归集币种',
    network VARCHAR(32) NOT NULL COMMENT '链网络',
    tx_hash VARCHAR(128) NULL COMMENT '链上交易哈希',
    status VARCHAR(32) NOT NULL DEFAULT 'PENDING' COMMENT '归集订单状态',
    adapter_status VARCHAR(64) NULL COMMENT '外部适配器状态',
    remark VARCHAR(500) NULL COMMENT '归集备注',
    created_by BIGINT NOT NULL COMMENT '创建管理员ID',
    reviewed_at DATETIME(6) NULL COMMENT '审核或确认时间',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间',
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '更新时间',
    CONSTRAINT fk_collection_orders_channel FOREIGN KEY (channel_id) REFERENCES payment_channels(id),
    CONSTRAINT fk_collection_orders_created_by FOREIGN KEY (created_by) REFERENCES users(id),
    INDEX idx_collection_orders_channel_id (channel_id),
    INDEX idx_collection_orders_status (status),
    INDEX idx_collection_orders_created_by (created_by)
) COMMENT='归集订单审计表';

INSERT INTO payment_channels (channel_code, name, currency, network, deposit_address, collection_address, withdraw_enabled, recharge_enabled, auto_callback_enabled, auto_withdraw_enabled, min_recharge_amount, min_withdraw_amount, withdraw_fee, sort_order, enabled, remark)
VALUES
    ('USDT_TRC20_MANUAL', 'USDT TRC20 手动通道', 'USDT', 'TRC20', 'Txxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx', 'Tyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyy', TRUE, TRUE, FALSE, FALSE, 1.00000000, 10.00000000, 1.00000000, 10, TRUE, '默认手动审核通道；自动回调和自动提现仅保留适配边界，不写入任何真实第三方密钥。'),
    ('USDT_ERC20_MANUAL', 'USDT ERC20 手动通道', 'USDT', 'ERC20', '0x0000000000000000000000000000000000000000', '0x1111111111111111111111111111111111111111', TRUE, TRUE, FALSE, FALSE, 10.00000000, 20.00000000, 5.00000000, 20, TRUE, '默认 ERC20 手动通道；用于运营配置展示和订单审计。');

INSERT INTO admin_permissions (code, name, module, path_pattern, methods, menu_path, sort_order)
VALUES
    ('payment:view', '支付通道查看', '支付通道', '/payment/admin/**', 'GET', '/admin/payments', 190),
    ('payment:write', '支付通道维护', '支付通道', '/payment/admin/**', 'POST,PUT', '/admin/payments', 191),
    ('payment:collection', '归集订单维护', '支付通道', '/payment/admin/collection-orders/**', 'POST,PUT', '/admin/payments', 192);

INSERT INTO admin_role_permissions (role_id, permission_id)
SELECT role.id, permission.id
FROM admin_roles role
JOIN admin_permissions permission ON permission.code IN ('payment:view', 'payment:write', 'payment:collection')
WHERE role.code IN ('SUPER_ADMIN', 'FINANCE');