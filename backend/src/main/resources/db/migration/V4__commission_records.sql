CREATE TABLE commission_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '返佣记录主键ID',
    user_id BIGINT NOT NULL COMMENT '获得返佣用户ID',
    source_user_id BIGINT NOT NULL COMMENT '贡献收益的下级用户ID',
    source_biz_no VARCHAR(96) NOT NULL COMMENT '来源业务单号',
    base_amount DECIMAL(24, 8) NOT NULL COMMENT '计算返佣的基础金额',
    rate DECIMAL(10, 6) NOT NULL COMMENT '返佣比例',
    amount DECIMAL(24, 8) NOT NULL COMMENT '返佣金额',
    status VARCHAR(32) NOT NULL DEFAULT 'SETTLED' COMMENT '返佣状态',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间',
    UNIQUE KEY uk_commission_source (source_biz_no),
    INDEX idx_commission_user_id (user_id),
    INDEX idx_commission_source_user_id (source_user_id),
    CONSTRAINT fk_commission_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_commission_source_user FOREIGN KEY (source_user_id) REFERENCES users(id)
) COMMENT='邀请返佣记录表';