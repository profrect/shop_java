ALTER TABLE tasks
    ADD COLUMN reward_mode VARCHAR(32) NOT NULL DEFAULT 'FIXED' COMMENT '奖励计算模式' AFTER reward,
    ADD COLUMN daily_claim_limit INT NOT NULL DEFAULT 0 COMMENT '每日领取限制次数' AFTER required_vip_level,
    ADD COLUMN min_available_balance DECIMAL(24, 8) NOT NULL DEFAULT 0 COMMENT '领取所需最低可用余额' AFTER daily_claim_limit,
    ADD INDEX idx_tasks_reward_mode (reward_mode);

ALTER TABLE task_records
    ADD INDEX idx_task_records_task_created (task_id, created_at);