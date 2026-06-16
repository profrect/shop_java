CREATE TABLE task_products (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(128) NOT NULL,
    description TEXT NULL,
    image_url VARCHAR(500) NULL,
    price DECIMAL(24, 8) NOT NULL DEFAULT 0.00000000,
    sort_order INT NOT NULL DEFAULT 0,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    INDEX idx_task_products_enabled_sort (enabled, sort_order, id),
    INDEX idx_task_products_created_at (created_at)
);

CREATE TABLE task_center_items (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    product_id BIGINT NULL,
    title VARCHAR(128) NOT NULL,
    description TEXT NULL,
    task_type VARCHAR(32) NOT NULL DEFAULT 'PRODUCT',
    reward DECIMAL(24, 8) NOT NULL DEFAULT 0.00000000,
    reward_mode VARCHAR(32) NOT NULL DEFAULT 'FIXED',
    required_vip_level INT NOT NULL DEFAULT 0,
    daily_claim_limit INT NOT NULL DEFAULT 0,
    min_available_balance DECIMAL(24, 8) NOT NULL DEFAULT 0.00000000,
    proof_required BOOLEAN NOT NULL DEFAULT TRUE,
    proof_requirement VARCHAR(500) NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'ENABLED',
    sort_order INT NOT NULL DEFAULT 0,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_task_center_items_product FOREIGN KEY (product_id) REFERENCES task_products(id),
    INDEX idx_task_center_items_status_sort (status, sort_order, id),
    INDEX idx_task_center_items_product_id (product_id),
    INDEX idx_task_center_items_task_type (task_type)
);

CREATE TABLE task_center_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    task_item_id BIGINT NOT NULL,
    plan_id BIGINT NULL,
    plan_record_id BIGINT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'CLAIMED',
    reward DECIMAL(24, 8) NOT NULL DEFAULT 0.00000000,
    biz_no VARCHAR(64) NOT NULL UNIQUE,
    proof_text VARCHAR(1000) NULL,
    proof_image_url VARCHAR(500) NULL,
    submit_note VARCHAR(500) NULL,
    review_remark VARCHAR(500) NULL,
    reviewed_by BIGINT NULL,
    submitted_at DATETIME(6) NULL,
    reviewed_at DATETIME(6) NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_task_center_records_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_task_center_records_item FOREIGN KEY (task_item_id) REFERENCES task_center_items(id),
    UNIQUE KEY uk_task_center_records_user_item (user_id, task_item_id),
    INDEX idx_task_center_records_user_id (user_id),
    INDEX idx_task_center_records_status (status),
    INDEX idx_task_center_records_item_id (task_item_id),
    INDEX idx_task_center_records_plan_record_id (plan_record_id),
    INDEX idx_task_center_records_created_at (created_at)
);

CREATE TABLE task_plans (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(128) NOT NULL,
    description TEXT NULL,
    required_vip_level INT NOT NULL DEFAULT 0,
    max_members INT NOT NULL DEFAULT 0,
    auto_assign_enabled BOOLEAN NOT NULL DEFAULT FALSE,
    status VARCHAR(32) NOT NULL DEFAULT 'ENABLED',
    sort_order INT NOT NULL DEFAULT 0,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    INDEX idx_task_plans_auto_status_sort (auto_assign_enabled, status, sort_order, id),
    INDEX idx_task_plans_status_sort (status, sort_order, id)
);

CREATE TABLE task_plan_items (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    plan_id BIGINT NOT NULL,
    task_item_id BIGINT NOT NULL,
    sort_order INT NOT NULL DEFAULT 0,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_task_plan_items_plan FOREIGN KEY (plan_id) REFERENCES task_plans(id),
    CONSTRAINT fk_task_plan_items_task_item FOREIGN KEY (task_item_id) REFERENCES task_center_items(id),
    UNIQUE KEY uk_task_plan_items_plan_task (plan_id, task_item_id),
    INDEX idx_task_plan_items_plan_sort (plan_id, sort_order, id),
    INDEX idx_task_plan_items_task_item_id (task_item_id)
);

CREATE TABLE task_plan_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    plan_id BIGINT NOT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE',
    source VARCHAR(32) NOT NULL DEFAULT 'MANUAL',
    current_step INT NOT NULL DEFAULT 0,
    total_steps INT NOT NULL DEFAULT 0,
    assigned_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    completed_at DATETIME(6) NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_task_plan_records_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_task_plan_records_plan FOREIGN KEY (plan_id) REFERENCES task_plans(id),
    UNIQUE KEY uk_task_plan_records_user_plan (user_id, plan_id),
    INDEX idx_task_plan_records_user_id (user_id),
    INDEX idx_task_plan_records_plan_status (plan_id, status),
    INDEX idx_task_plan_records_status (status)
);

ALTER TABLE task_center_records
    ADD CONSTRAINT fk_task_center_records_plan FOREIGN KEY (plan_id) REFERENCES task_plans(id),
    ADD CONSTRAINT fk_task_center_records_plan_record FOREIGN KEY (plan_record_id) REFERENCES task_plan_records(id);

INSERT INTO task_products (name, description, image_url, price, sort_order, enabled)
VALUES
    ('新手浏览商品', '用于新用户体验任务流程的基础商品。', NULL, 9.90000000, 10, TRUE),
    ('视频互动商品', '用于视频观看、点赞和互动类任务展示。', NULL, 19.90000000, 20, TRUE),
    ('VA 服务商品', '用于 VA 任务、资料整理和虚拟助理场景。', NULL, 29.90000000, 30, TRUE);

INSERT INTO task_center_items (product_id, title, description, task_type, reward, reward_mode, required_vip_level, daily_claim_limit, min_available_balance, proof_required, proof_requirement, status, sort_order)
SELECT product.id, '浏览商品详情', '进入指定商品页面并提交浏览备注。', 'PRODUCT', 1.50000000, 'FIXED', 0, 0, 0.00000000, TRUE, '请提交商品浏览备注或截图地址。', 'ENABLED', 10
FROM task_products product WHERE product.name = '新手浏览商品'
UNION ALL
SELECT product.id, '观看视频任务', '按要求完成视频观看并提交截图。', 'VIDEO', 2.20000000, 'VIP_BONUS', 0, 50, 0.00000000, TRUE, '请提交视频完成截图地址。', 'ENABLED', 20
FROM task_products product WHERE product.name = '视频互动商品'
UNION ALL
SELECT product.id, 'VA 资料整理任务', '按任务要求整理资料并提交完成说明。', 'VA', 5.00000000, 'VIP_BONUS', 1, 20, 50.00000000, TRUE, '请提交资料整理结果说明或链接。', 'ENABLED', 30
FROM task_products product WHERE product.name = 'VA 服务商品';

INSERT INTO task_plans (name, description, required_vip_level, max_members, auto_assign_enabled, status, sort_order)
VALUES
    ('新手成长计划', '自动拉入符合条件的新用户，按顺序完成商品浏览和视频互动任务。', 0, 0, TRUE, 'ENABLED', 10),
    ('VIP VA 计划', '面向 VIP1 及以上会员的 VA 任务计划。', 1, 100, FALSE, 'ENABLED', 20);

INSERT INTO task_plan_items (plan_id, task_item_id, sort_order)
SELECT plan.id, item.id, item.sort_order
FROM task_plans plan
JOIN task_center_items item ON item.title IN ('浏览商品详情', '观看视频任务')
WHERE plan.name = '新手成长计划';

INSERT INTO task_plan_items (plan_id, task_item_id, sort_order)
SELECT plan.id, item.id, 10
FROM task_plans plan
JOIN task_center_items item ON item.title = 'VA 资料整理任务'
WHERE plan.name = 'VIP VA 计划';

INSERT INTO admin_permissions (code, name, module, path_pattern, methods, menu_path, sort_order)
VALUES
    ('task-center:view', '任务中心查看', '任务中心', '/task-center/admin/**', 'GET', '/admin/task-center', 180),
    ('task-center:write', '任务中心维护', '任务中心', '/task-center/admin/**', 'POST,PUT', '/admin/task-center', 181),
    ('task-center:review', '任务中心审核', '任务中心', '/task-center/admin/records/**', 'POST', '/admin/task-center', 182);

INSERT INTO admin_role_permissions (role_id, permission_id)
SELECT role.id, permission.id
FROM admin_roles role
JOIN admin_permissions permission ON permission.code IN ('task-center:view', 'task-center:write', 'task-center:review')
WHERE role.code IN ('SUPER_ADMIN', 'OPERATIONS');