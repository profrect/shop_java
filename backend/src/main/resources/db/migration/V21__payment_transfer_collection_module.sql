CREATE TABLE payment_channels (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    channel_code VARCHAR(64) NOT NULL UNIQUE,
    name VARCHAR(128) NOT NULL,
    currency VARCHAR(16) NOT NULL DEFAULT 'USDT',
    network VARCHAR(32) NOT NULL,
    deposit_address VARCHAR(192) NULL,
    collection_address VARCHAR(192) NULL,
    withdraw_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    recharge_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    auto_callback_enabled BOOLEAN NOT NULL DEFAULT FALSE,
    auto_withdraw_enabled BOOLEAN NOT NULL DEFAULT FALSE,
    min_recharge_amount DECIMAL(24, 8) NOT NULL DEFAULT 0.00000000,
    min_withdraw_amount DECIMAL(24, 8) NOT NULL DEFAULT 0.00000000,
    withdraw_fee DECIMAL(24, 8) NOT NULL DEFAULT 0.00000000,
    sort_order INT NOT NULL DEFAULT 0,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    remark VARCHAR(500) NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    INDEX idx_payment_channels_enabled_sort (enabled, sort_order, id),
    INDEX idx_payment_channels_network (network)
);

CREATE TABLE transfer_orders (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_no VARCHAR(64) NOT NULL UNIQUE,
    from_user_id BIGINT NOT NULL,
    to_user_id BIGINT NOT NULL,
    amount DECIMAL(24, 8) NOT NULL,
    currency VARCHAR(16) NOT NULL DEFAULT 'USDT',
    status VARCHAR(32) NOT NULL DEFAULT 'COMPLETED',
    remark VARCHAR(255) NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_transfer_orders_from_user FOREIGN KEY (from_user_id) REFERENCES users(id),
    CONSTRAINT fk_transfer_orders_to_user FOREIGN KEY (to_user_id) REFERENCES users(id),
    INDEX idx_transfer_orders_from_user_id (from_user_id, id),
    INDEX idx_transfer_orders_to_user_id (to_user_id, id),
    INDEX idx_transfer_orders_status (status)
);

CREATE TABLE payment_orders (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_no VARCHAR(64) NOT NULL UNIQUE,
    user_id BIGINT NOT NULL,
    channel_id BIGINT NOT NULL,
    order_type VARCHAR(32) NOT NULL,
    amount DECIMAL(24, 8) NOT NULL,
    currency VARCHAR(16) NOT NULL DEFAULT 'USDT',
    network VARCHAR(32) NOT NULL,
    address VARCHAR(192) NULL,
    tx_hash VARCHAR(128) NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'PENDING',
    adapter_status VARCHAR(64) NULL,
    callback_payload TEXT NULL,
    remark VARCHAR(500) NULL,
    reviewed_at DATETIME(6) NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_payment_orders_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_payment_orders_channel FOREIGN KEY (channel_id) REFERENCES payment_channels(id),
    INDEX idx_payment_orders_user_id (user_id, id),
    INDEX idx_payment_orders_channel_id (channel_id),
    INDEX idx_payment_orders_status (status),
    INDEX idx_payment_orders_type_status (order_type, status)
);

CREATE TABLE collection_orders (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_no VARCHAR(64) NOT NULL UNIQUE,
    channel_id BIGINT NOT NULL,
    source_address VARCHAR(192) NOT NULL,
    target_address VARCHAR(192) NOT NULL,
    amount DECIMAL(24, 8) NOT NULL,
    currency VARCHAR(16) NOT NULL DEFAULT 'USDT',
    network VARCHAR(32) NOT NULL,
    tx_hash VARCHAR(128) NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'PENDING',
    adapter_status VARCHAR(64) NULL,
    remark VARCHAR(500) NULL,
    created_by BIGINT NOT NULL,
    reviewed_at DATETIME(6) NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_collection_orders_channel FOREIGN KEY (channel_id) REFERENCES payment_channels(id),
    CONSTRAINT fk_collection_orders_created_by FOREIGN KEY (created_by) REFERENCES users(id),
    INDEX idx_collection_orders_channel_id (channel_id),
    INDEX idx_collection_orders_status (status),
    INDEX idx_collection_orders_created_by (created_by)
);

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