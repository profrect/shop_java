CREATE TABLE admin_operation_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '后台操作日志主键ID',
    admin_id BIGINT NOT NULL COMMENT '管理员用户ID',
    admin_account VARCHAR(64) NOT NULL COMMENT '管理员账号',
    method VARCHAR(16) NOT NULL COMMENT '请求方法',
    path VARCHAR(512) NOT NULL COMMENT '请求路径',
    query_string VARCHAR(1024) NULL COMMENT '请求查询参数',
    action VARCHAR(128) NOT NULL COMMENT '操作动作',
    status_code INT NOT NULL COMMENT '响应状态码',
    success BOOLEAN NOT NULL COMMENT '是否成功',
    duration_ms BIGINT NOT NULL COMMENT '请求耗时毫秒',
    ip_address VARCHAR(64) NULL COMMENT '操作IP地址',
    user_agent VARCHAR(512) NULL COMMENT '浏览器用户代理',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间',
    INDEX idx_admin_operation_logs_admin_id (admin_id),
    INDEX idx_admin_operation_logs_created_at (created_at),
    INDEX idx_admin_operation_logs_action (action),
    CONSTRAINT fk_admin_operation_logs_admin FOREIGN KEY (admin_id) REFERENCES users(id)
) COMMENT='后台操作审计日志表';