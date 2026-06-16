CREATE TABLE operation_ranking_entries (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '运营榜单主键ID',
    ranking_type VARCHAR(32) NOT NULL COMMENT '榜单类型',
    display_name VARCHAR(128) NOT NULL COMMENT '展示名称',
    amount DECIMAL(24, 8) NOT NULL DEFAULT 0.00000000 COMMENT '展示金额',
    sort_order INT NOT NULL DEFAULT 0 COMMENT '排序值',
    enabled BOOLEAN NOT NULL DEFAULT TRUE COMMENT '是否启用',
    remark VARCHAR(500) NULL COMMENT '运营备注',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间',
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '更新时间',
    UNIQUE KEY uk_operation_ranking_entries_type_name (ranking_type, display_name),
    INDEX idx_operation_ranking_entries_type_enabled (ranking_type, enabled),
    INDEX idx_operation_ranking_entries_sort (sort_order, id)
) COMMENT='运营展示榜单数据表';

INSERT INTO operation_ranking_entries (ranking_type, display_name, amount, sort_order, enabled, remark)
VALUES
    ('EARNING', 'Sofia***88', 328.50000000, 10, TRUE, '运营展示收益榜样例数据'),
    ('EARNING', 'Mason***26', 286.00000000, 20, TRUE, '运营展示收益榜样例数据'),
    ('RECHARGE', 'Ava***91', 1200.00000000, 10, TRUE, '运营展示充值榜样例数据'),
    ('TASK_REWARD', 'Leo***57', 168.80000000, 10, TRUE, '运营展示任务收益榜样例数据'),
    ('HOME_EARNING_FEED', 'Olivia***39', 12.50000000, 10, TRUE, '首页滚动收益名单样例数据'),
    ('HOME_EARNING_FEED', 'Noah***63', 8.80000000, 20, TRUE, '首页滚动收益名单样例数据');

INSERT INTO admin_permissions (code, name, module, path_pattern, methods, menu_path, sort_order)
VALUES
    ('ranking:view', '排行榜查看', '排行榜管理', '/rankings/admin/**', 'GET', '/admin/rankings', 140),
    ('ranking:write', '运营榜单维护', '排行榜管理', '/rankings/admin/**', 'POST,PUT,DELETE', '/admin/rankings', 141);

INSERT INTO admin_role_permissions (role_id, permission_id)
SELECT role.id, permission.id
FROM admin_roles role
JOIN admin_permissions permission ON permission.code IN ('ranking:view', 'ranking:write')
WHERE role.code IN ('SUPER_ADMIN', 'OPERATIONS');