ALTER TABLE users
    ADD COLUMN role VARCHAR(32) NOT NULL DEFAULT 'MEMBER' COMMENT '用户角色类型' AFTER status;

CREATE INDEX idx_users_role ON users (role);