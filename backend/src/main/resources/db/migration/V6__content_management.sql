CREATE TABLE content_banners (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '轮播图主键ID',
    title VARCHAR(128) NOT NULL COMMENT '轮播标题',
    subtitle VARCHAR(255) NULL COMMENT '轮播副标题',
    image_url VARCHAR(512) NULL COMMENT '图片地址',
    link_url VARCHAR(512) NULL COMMENT '跳转地址',
    sort_order INT NOT NULL DEFAULT 0 COMMENT '排序值',
    enabled BOOLEAN NOT NULL DEFAULT TRUE COMMENT '是否启用',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间',
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '更新时间',
    INDEX idx_content_banners_enabled_sort (enabled, sort_order)
) COMMENT='首页轮播图配置表';

CREATE TABLE content_announcements (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '公告主键ID',
    title VARCHAR(128) NOT NULL COMMENT '公告标题',
    content TEXT NOT NULL COMMENT '公告内容',
    sort_order INT NOT NULL DEFAULT 0 COMMENT '排序值',
    enabled BOOLEAN NOT NULL DEFAULT TRUE COMMENT '是否启用',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间',
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '更新时间',
    INDEX idx_content_announcements_enabled_sort (enabled, sort_order)
) COMMENT='平台公告配置表';

CREATE TABLE content_articles (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '文章主键ID',
    title VARCHAR(128) NOT NULL COMMENT '文章标题',
    summary VARCHAR(255) NULL COMMENT '文章摘要',
    content TEXT NOT NULL COMMENT '文章内容',
    category VARCHAR(32) NOT NULL COMMENT '文章分类',
    sort_order INT NOT NULL DEFAULT 0 COMMENT '排序值',
    enabled BOOLEAN NOT NULL DEFAULT TRUE COMMENT '是否启用',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间',
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '更新时间',
    INDEX idx_content_articles_category_enabled_sort (category, enabled, sort_order)
) COMMENT='内容文章配置表';

INSERT INTO content_banners (title, subtitle, image_url, link_url, sort_order, enabled)
VALUES
    ('任务商城收益中心', '完成每日任务，获取会员成长收益', NULL, '/tasks', 10, TRUE),
    ('VIP 会员权益', '升级等级，解锁更多任务额度和团队收益', NULL, '/tasks', 20, TRUE);

INSERT INTO content_announcements (title, content, sort_order, enabled)
VALUES
    ('平台公告', '充值、提现、任务收益和邀请返佣已接入真实账务流水，请以钱包记录为准。', 10, TRUE),
    ('提现提示', '提现前需要完成实名认证，审核通过后方可提交提现申请。', 20, TRUE);

INSERT INTO content_articles (title, summary, content, category, sort_order, enabled)
VALUES
    ('新手帮助', '了解任务商城的注册、充值、任务和收益流程。', '注册账号后可进入任务大厅领取任务，完成提交后收益会自动进入钱包余额。', 'HELP', 10, TRUE),
    ('用户协议', '平台账号、任务、钱包和风控规则说明。', '用户应确保账号信息真实有效，平台会根据实名、余额、任务状态和风控规则处理业务申请。', 'AGREEMENT', 20, TRUE),
    ('公司简介', '任务商城会员收益平台。', '平台围绕任务、会员、钱包和团队返佣构建完整运营闭环。', 'ABOUT', 30, TRUE);