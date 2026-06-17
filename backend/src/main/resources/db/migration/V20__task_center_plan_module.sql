CREATE TABLE task_products (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '商品主键ID',
    name VARCHAR(128) NOT NULL COMMENT '商品名称',
    description TEXT NULL COMMENT '商品说明',
    image_url VARCHAR(500) NULL COMMENT '商品图片地址',
    price DECIMAL(24, 8) NOT NULL DEFAULT 0.00000000 COMMENT '商品展示价格',
    sort_order INT NOT NULL DEFAULT 0 COMMENT '排序值',
    enabled BOOLEAN NOT NULL DEFAULT TRUE COMMENT '是否启用',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间',
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '更新时间',
    INDEX idx_task_products_enabled_sort (enabled, sort_order, id),
    INDEX idx_task_products_created_at (created_at)
) COMMENT='任务商品配置表';

CREATE TABLE task_center_items (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '任务中心任务主键ID',
    product_id BIGINT NULL COMMENT '关联商品ID',
    title VARCHAR(128) NOT NULL COMMENT '任务标题',
    description TEXT NULL COMMENT '任务说明',
    task_type VARCHAR(32) NOT NULL DEFAULT 'PRODUCT' COMMENT '任务类型',
    reward DECIMAL(24, 8) NOT NULL DEFAULT 0.00000000 COMMENT '任务基础奖励',
    reward_mode VARCHAR(32) NOT NULL DEFAULT 'FIXED' COMMENT '奖励计算模式',
    required_vip_level INT NOT NULL DEFAULT 0 COMMENT '领取所需VIP等级',
    daily_claim_limit INT NOT NULL DEFAULT 0 COMMENT '每日领取限制次数',
    min_available_balance DECIMAL(24, 8) NOT NULL DEFAULT 0.00000000 COMMENT '领取所需最低可用余额',
    proof_required BOOLEAN NOT NULL DEFAULT TRUE COMMENT '是否需要提交凭证',
    proof_requirement VARCHAR(500) NULL COMMENT '凭证提交要求',
    status VARCHAR(32) NOT NULL DEFAULT 'ENABLED' COMMENT '任务状态',
    sort_order INT NOT NULL DEFAULT 0 COMMENT '排序值',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间',
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '更新时间',
    CONSTRAINT fk_task_center_items_product FOREIGN KEY (product_id) REFERENCES task_products(id),
    INDEX idx_task_center_items_status_sort (status, sort_order, id),
    INDEX idx_task_center_items_product_id (product_id),
    INDEX idx_task_center_items_task_type (task_type)
) COMMENT='任务中心任务配置表';

CREATE TABLE task_center_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '任务中心记录主键ID',
    user_id BIGINT NOT NULL COMMENT '领取用户ID',
    task_item_id BIGINT NOT NULL COMMENT '任务中心任务ID',
    plan_id BIGINT NULL COMMENT '关联任务计划ID',
    plan_record_id BIGINT NULL COMMENT '关联任务计划记录ID',
    status VARCHAR(32) NOT NULL DEFAULT 'CLAIMED' COMMENT '任务记录状态',
    reward DECIMAL(24, 8) NOT NULL DEFAULT 0.00000000 COMMENT '应发奖励金额',
    biz_no VARCHAR(64) NOT NULL UNIQUE COMMENT '奖励入账业务单号',
    proof_text VARCHAR(1000) NULL COMMENT '提交凭证文本',
    proof_image_url VARCHAR(500) NULL COMMENT '提交凭证图片地址',
    submit_note VARCHAR(500) NULL COMMENT '用户提交说明',
    review_remark VARCHAR(500) NULL COMMENT '审核备注',
    reviewed_by BIGINT NULL COMMENT '审核管理员ID',
    submitted_at DATETIME(6) NULL COMMENT '提交时间',
    reviewed_at DATETIME(6) NULL COMMENT '审核时间',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间',
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '更新时间',
    CONSTRAINT fk_task_center_records_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_task_center_records_item FOREIGN KEY (task_item_id) REFERENCES task_center_items(id),
    UNIQUE KEY uk_task_center_records_user_item (user_id, task_item_id),
    INDEX idx_task_center_records_user_id (user_id),
    INDEX idx_task_center_records_status (status),
    INDEX idx_task_center_records_item_id (task_item_id),
    INDEX idx_task_center_records_plan_record_id (plan_record_id),
    INDEX idx_task_center_records_created_at (created_at)
) COMMENT='任务中心领取提交记录表';

CREATE TABLE task_plans (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '任务计划主键ID',
    name VARCHAR(128) NOT NULL COMMENT '任务计划名称',
    description TEXT NULL COMMENT '任务计划说明',
    required_vip_level INT NOT NULL DEFAULT 0 COMMENT '加入所需VIP等级',
    max_members INT NOT NULL DEFAULT 0 COMMENT '最多成员数量',
    auto_assign_enabled BOOLEAN NOT NULL DEFAULT FALSE COMMENT '是否启用自动拉入',
    status VARCHAR(32) NOT NULL DEFAULT 'ENABLED' COMMENT '任务计划状态',
    sort_order INT NOT NULL DEFAULT 0 COMMENT '排序值',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间',
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '更新时间',
    INDEX idx_task_plans_auto_status_sort (auto_assign_enabled, status, sort_order, id),
    INDEX idx_task_plans_status_sort (status, sort_order, id)
) COMMENT='任务计划配置表';

CREATE TABLE task_plan_items (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '任务计划明细主键ID',
    plan_id BIGINT NOT NULL COMMENT '任务计划ID',
    task_item_id BIGINT NOT NULL COMMENT '任务中心任务ID',
    sort_order INT NOT NULL DEFAULT 0 COMMENT '计划内排序值',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间',
    CONSTRAINT fk_task_plan_items_plan FOREIGN KEY (plan_id) REFERENCES task_plans(id),
    CONSTRAINT fk_task_plan_items_task_item FOREIGN KEY (task_item_id) REFERENCES task_center_items(id),
    UNIQUE KEY uk_task_plan_items_plan_task (plan_id, task_item_id),
    INDEX idx_task_plan_items_plan_sort (plan_id, sort_order, id),
    INDEX idx_task_plan_items_task_item_id (task_item_id)
) COMMENT='任务计划任务明细表';

CREATE TABLE task_plan_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '任务计划记录主键ID',
    user_id BIGINT NOT NULL COMMENT '计划成员用户ID',
    plan_id BIGINT NOT NULL COMMENT '任务计划ID',
    status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE' COMMENT '计划记录状态',
    source VARCHAR(32) NOT NULL DEFAULT 'MANUAL' COMMENT '加入来源',
    current_step INT NOT NULL DEFAULT 0 COMMENT '当前完成步骤数',
    total_steps INT NOT NULL DEFAULT 0 COMMENT '计划总步骤数',
    assigned_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '分配时间',
    completed_at DATETIME(6) NULL COMMENT '完成时间',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间',
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '更新时间',
    CONSTRAINT fk_task_plan_records_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_task_plan_records_plan FOREIGN KEY (plan_id) REFERENCES task_plans(id),
    UNIQUE KEY uk_task_plan_records_user_plan (user_id, plan_id),
    INDEX idx_task_plan_records_user_id (user_id),
    INDEX idx_task_plan_records_plan_status (plan_id, status),
    INDEX idx_task_plan_records_status (status)
) COMMENT='用户任务计划记录表';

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