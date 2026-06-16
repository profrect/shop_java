ALTER TABLE task_records
    ADD COLUMN submit_note VARCHAR(500) NULL COMMENT '用户提交说明' AFTER reward;

INSERT INTO vip_levels (level_no, name, price, daily_task_limit, commission_rate, enabled)
VALUES
    (0, 'VIP0', 0.00000000, 3, 0.010000, TRUE),
    (1, 'VIP1', 100.00000000, 10, 0.020000, TRUE),
    (2, 'VIP2', 300.00000000, 25, 0.030000, TRUE),
    (3, 'VIP3', 800.00000000, 60, 0.050000, TRUE)
ON DUPLICATE KEY UPDATE
    name = VALUES(name),
    price = VALUES(price),
    daily_task_limit = VALUES(daily_task_limit),
    commission_rate = VALUES(commission_rate),
    enabled = VALUES(enabled);

INSERT INTO tasks (title, description, reward, required_vip_level, status)
VALUES
    ('新人体验任务', '完成一次平台浏览并提交体验备注，帮助新用户熟悉任务流程。', 1.20000000, 0, 'ENABLED'),
    ('商城关注任务', '按任务要求关注指定商城页面，提交关注截图或备注。', 2.50000000, 0, 'ENABLED'),
    ('优质评价任务', '完成指定商品评价并提交评价凭证，高等级会员可领取。', 6.00000000, 1, 'ENABLED')
ON DUPLICATE KEY UPDATE
    title = VALUES(title);