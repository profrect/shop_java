CREATE TABLE share_tasks (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '分享任务主键ID',
    title VARCHAR(128) NOT NULL COMMENT '分享任务标题',
    description TEXT NULL COMMENT '分享任务说明',
    reward DECIMAL(24, 8) NOT NULL DEFAULT 0.00000000 COMMENT '审核通过奖励金额',
    required_vip_level INT NOT NULL DEFAULT 0 COMMENT '领取所需VIP等级',
    daily_claim_limit INT NOT NULL DEFAULT 0 COMMENT '每日领取限制次数',
    proof_requirement VARCHAR(500) NULL COMMENT '凭证提交要求',
    status VARCHAR(32) NOT NULL DEFAULT 'ENABLED' COMMENT '分享任务状态',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间',
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '更新时间',
    INDEX idx_share_tasks_status (status),
    INDEX idx_share_tasks_created_at (created_at)
) COMMENT='分享任务配置表';

CREATE TABLE share_task_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '分享任务记录主键ID',
    user_id BIGINT NOT NULL COMMENT '领取用户ID',
    share_task_id BIGINT NOT NULL COMMENT '分享任务ID',
    status VARCHAR(32) NOT NULL DEFAULT 'CLAIMED' COMMENT '分享任务记录状态',
    reward DECIMAL(24, 8) NOT NULL DEFAULT 0.00000000 COMMENT '应发奖励金额',
    proof_text VARCHAR(1000) NULL COMMENT '提交凭证文本',
    proof_image_url VARCHAR(500) NULL COMMENT '提交凭证图片地址',
    biz_no VARCHAR(64) NOT NULL UNIQUE COMMENT '奖励入账业务单号',
    review_remark VARCHAR(500) NULL COMMENT '审核备注',
    reviewed_by BIGINT NULL COMMENT '审核管理员ID',
    submitted_at DATETIME(6) NULL COMMENT '提交时间',
    reviewed_at DATETIME(6) NULL COMMENT '审核时间',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间',
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '更新时间',
    CONSTRAINT fk_share_task_records_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_share_task_records_task FOREIGN KEY (share_task_id) REFERENCES share_tasks(id),
    UNIQUE KEY uk_share_task_records_user_task (user_id, share_task_id),
    INDEX idx_share_task_records_status (status),
    INDEX idx_share_task_records_user_id (user_id),
    INDEX idx_share_task_records_task_id (share_task_id),
    INDEX idx_share_task_records_created_at (created_at)
) COMMENT='分享任务领取提交记录表';

INSERT INTO share_tasks (title, description, reward, required_vip_level, daily_claim_limit, proof_requirement, status)
VALUES
    ('分享平台邀请链接', '将个人邀请链接分享到社交平台，提交截图后等待后台审核。', 1.00000000, 0, 0, '请提交包含邀请链接或邀请码的分享截图地址。', 'ENABLED'),
    ('发布平台体验笔记', '在社群或内容平台发布平台体验笔记，提交内容链接或截图。', 2.00000000, 1, 20, '请提交公开可访问的内容链接或截图地址。', 'ENABLED');

INSERT INTO admin_permissions (code, name, module, path_pattern, methods, menu_path, sort_order)
VALUES
    ('share-task:view', '分享任务查看', '分享任务', '/share-tasks/admin/**', 'GET', '/admin/share-tasks', 120),
    ('share-task:write', '分享任务维护', '分享任务', '/share-tasks/admin/**', 'POST,PUT', '/admin/share-tasks', 121);

INSERT INTO admin_role_permissions (role_id, permission_id)
SELECT role.id, permission.id
FROM admin_roles role
JOIN admin_permissions permission ON permission.code IN ('share-task:view', 'share-task:write')
WHERE role.code IN ('SUPER_ADMIN', 'OPERATIONS');