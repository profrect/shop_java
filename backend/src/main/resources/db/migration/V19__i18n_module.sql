ALTER TABLE content_banners
    ADD COLUMN language_code VARCHAR(16) NOT NULL DEFAULT 'zh-CN' COMMENT '内容语言编码' AFTER id;

ALTER TABLE content_announcements
    ADD COLUMN language_code VARCHAR(16) NOT NULL DEFAULT 'zh-CN' COMMENT '内容语言编码' AFTER id;

ALTER TABLE content_articles
    ADD COLUMN language_code VARCHAR(16) NOT NULL DEFAULT 'zh-CN' COMMENT '内容语言编码' AFTER id;

CREATE INDEX idx_content_banners_language_enabled_sort ON content_banners (language_code, enabled, sort_order, id);
CREATE INDEX idx_content_announcements_language_enabled_sort ON content_announcements (language_code, enabled, sort_order, id);
CREATE INDEX idx_content_articles_language_category_enabled_sort ON content_articles (language_code, category, enabled, sort_order, id);

CREATE TABLE i18n_languages (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '语言主键ID',
    code VARCHAR(16) NOT NULL UNIQUE COMMENT '语言编码',
    name VARCHAR(64) NOT NULL COMMENT '语言英文名称',
    native_name VARCHAR(64) NOT NULL COMMENT '语言本地名称',
    enabled BOOLEAN NOT NULL DEFAULT TRUE COMMENT '是否启用',
    default_language BOOLEAN NOT NULL DEFAULT FALSE COMMENT '是否默认语言',
    sort_order INT NOT NULL DEFAULT 0 COMMENT '排序值',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间',
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '更新时间',
    INDEX idx_i18n_languages_enabled_sort (enabled, sort_order, id),
    INDEX idx_i18n_languages_default (default_language)
) COMMENT='多语言语言配置表';

CREATE TABLE i18n_messages (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '文案主键ID',
    language_code VARCHAR(16) NOT NULL COMMENT '语言编码',
    message_key VARCHAR(128) NOT NULL COMMENT '文案键',
    message_value TEXT NOT NULL COMMENT '文案内容',
    description VARCHAR(255) NULL COMMENT '文案说明',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间',
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '更新时间',
    UNIQUE KEY uk_i18n_messages_language_key (language_code, message_key),
    INDEX idx_i18n_messages_key (message_key),
    CONSTRAINT fk_i18n_messages_language FOREIGN KEY (language_code) REFERENCES i18n_languages(code)
) COMMENT='多语言文案资源表';

INSERT INTO i18n_languages (code, name, native_name, enabled, default_language, sort_order)
VALUES
    ('zh-CN', 'Chinese Simplified', '简体中文', TRUE, TRUE, 10),
    ('en-US', 'English', 'English', TRUE, FALSE, 20);

INSERT INTO i18n_messages (language_code, message_key, message_value, description)
VALUES
    ('zh-CN', 'appName', '任务商城', '前台应用名称'),
    ('zh-CN', 'nav.home', '首页', '底部导航：首页'),
    ('zh-CN', 'nav.tasks', '任务', '底部导航：任务'),
    ('zh-CN', 'nav.ranking', '排行', '底部导航：排行'),
    ('zh-CN', 'nav.messages', '消息', '底部导航：消息'),
    ('zh-CN', 'nav.checkins', '签到', '底部导航：签到'),
    ('zh-CN', 'nav.wallet', '钱包', '底部导航：钱包'),
    ('zh-CN', 'nav.account', '我的', '底部导航：我的'),
    ('zh-CN', 'home.enterTasks', '进入任务大厅', '首页任务大厅按钮'),
    ('zh-CN', 'home.noticeFallback', '平台公告、充值提醒、活动通知将在这里滚动展示。', '首页无公告时的默认提示'),
    ('zh-CN', 'home.defaultIntro', '会员成长、任务收益、钱包账务和邀请返佣的运营入口。', '首页默认简介'),
    ('zh-CN', 'home.quick.recharge', '充值', '首页快捷入口：充值'),
    ('zh-CN', 'home.quick.withdraw', '提现', '首页快捷入口：提现'),
    ('zh-CN', 'home.quick.tasks', '任务', '首页快捷入口：任务'),
    ('zh-CN', 'home.quick.share', '分享', '首页快捷入口：分享'),
    ('zh-CN', 'home.quick.lottery', '抽奖', '首页快捷入口：抽奖'),
    ('zh-CN', 'home.quick.ranking', '排行', '首页快捷入口：排行'),
    ('zh-CN', 'home.quick.invite', '邀请', '首页快捷入口：邀请'),
    ('zh-CN', 'home.unreadSuffix', '未读', '消息未读数量后缀'),
    ('zh-CN', 'home.modules', '运营模块', '首页运营模块标题'),
    ('zh-CN', 'home.companyProfile', '平台简介', '首页平台简介标题'),
    ('zh-CN', 'home.systemConfig', '系统配置', '首页系统配置说明'),
    ('zh-CN', 'home.customerService', '客服', '首页客服入口短标题'),
    ('zh-CN', 'home.onlineService', '在线客服', '首页客服入口标题'),
    ('zh-CN', 'home.customerServiceHint', '充值、提现、任务和账号问题可通过客服入口咨询。', '首页客服入口说明'),
    ('zh-CN', 'home.regulatory', '监管与合规', '首页监管区域标题'),
    ('zh-CN', 'home.regulatoryConfig', '后台监管机构配置', '首页监管区域说明'),
    ('zh-CN', 'home.compliance', '合规', '监管机构卡片短标题'),
    ('zh-CN', 'home.regulatoryFallback', '查看监管机构或合规说明', '监管机构默认说明'),
    ('zh-CN', 'home.helpAndNotice', '帮助与公告', '首页帮助公告标题'),
    ('zh-CN', 'home.contentConfig', '后台内容配置', '首页内容配置说明'),
    ('zh-CN', 'home.platformNotice', '平台通知', '公告弹窗短标题'),
    ('zh-CN', 'home.acknowledge', '我知道了', '弹窗确认按钮'),
    ('zh-CN', 'home.announcements', '平台公告', '公告弹窗标题'),
    ('zh-CN', 'category.help', '帮助', '内容分类：帮助'),
    ('zh-CN', 'category.agreement', '协议', '内容分类：协议'),
    ('zh-CN', 'category.privacy', '隐私', '内容分类：隐私'),
    ('zh-CN', 'category.about', '简介', '内容分类：简介'),
    ('en-US', 'appName', 'Task Mall', 'Frontend application name'),
    ('en-US', 'nav.home', 'Home', 'Bottom navigation: home'),
    ('en-US', 'nav.tasks', 'Tasks', 'Bottom navigation: tasks'),
    ('en-US', 'nav.ranking', 'Ranking', 'Bottom navigation: ranking'),
    ('en-US', 'nav.messages', 'Messages', 'Bottom navigation: messages'),
    ('en-US', 'nav.checkins', 'Check-in', 'Bottom navigation: check-in'),
    ('en-US', 'nav.wallet', 'Wallet', 'Bottom navigation: wallet'),
    ('en-US', 'nav.account', 'Account', 'Bottom navigation: account'),
    ('en-US', 'home.enterTasks', 'Enter Task Hall', 'Home task button'),
    ('en-US', 'home.noticeFallback', 'Platform announcements, recharge alerts and campaigns will scroll here.', 'Home default notice'),
    ('en-US', 'home.defaultIntro', 'An operation portal for VIP growth, task income, wallet ledgers and invite commissions.', 'Home default intro'),
    ('en-US', 'home.quick.recharge', 'Recharge', 'Home shortcut: recharge'),
    ('en-US', 'home.quick.withdraw', 'Withdraw', 'Home shortcut: withdraw'),
    ('en-US', 'home.quick.tasks', 'Tasks', 'Home shortcut: tasks'),
    ('en-US', 'home.quick.share', 'Share', 'Home shortcut: share'),
    ('en-US', 'home.quick.lottery', 'Lottery', 'Home shortcut: lottery'),
    ('en-US', 'home.quick.ranking', 'Ranking', 'Home shortcut: ranking'),
    ('en-US', 'home.quick.invite', 'Invite', 'Home shortcut: invite'),
    ('en-US', 'home.unreadSuffix', 'unread', 'Unread message suffix'),
    ('en-US', 'home.modules', 'Operation Modules', 'Home operation modules title'),
    ('en-US', 'home.companyProfile', 'Platform Profile', 'Home profile title'),
    ('en-US', 'home.systemConfig', 'System Config', 'Home system config label'),
    ('en-US', 'home.customerService', 'Support', 'Home service short label'),
    ('en-US', 'home.onlineService', 'Online Support', 'Home service title'),
    ('en-US', 'home.customerServiceHint', 'Contact support for recharge, withdrawal, task and account issues.', 'Home service hint'),
    ('en-US', 'home.regulatory', 'Regulation & Compliance', 'Home regulatory title'),
    ('en-US', 'home.regulatoryConfig', 'Admin regulatory configuration', 'Home regulatory subtitle'),
    ('en-US', 'home.compliance', 'Compliance', 'Regulatory card label'),
    ('en-US', 'home.regulatoryFallback', 'View regulatory agency or compliance notes', 'Regulatory default description'),
    ('en-US', 'home.helpAndNotice', 'Help & Notices', 'Home help title'),
    ('en-US', 'home.contentConfig', 'Admin content configuration', 'Home content subtitle'),
    ('en-US', 'home.platformNotice', 'Platform Notice', 'Popup short title'),
    ('en-US', 'home.acknowledge', 'Got it', 'Popup confirm button'),
    ('en-US', 'home.announcements', 'Platform Announcements', 'Announcement popup title'),
    ('en-US', 'category.help', 'Help', 'Content category: help'),
    ('en-US', 'category.agreement', 'Agreement', 'Content category: agreement'),
    ('en-US', 'category.privacy', 'Privacy', 'Content category: privacy'),
    ('en-US', 'category.about', 'About', 'Content category: about');

INSERT INTO admin_permissions (code, name, module, path_pattern, methods, menu_path, sort_order)
VALUES
    ('i18n:view', '多语言查看', '多语言', '/i18n/admin/**', 'GET', '/admin/i18n', 170),
    ('i18n:write', '多语言维护', '多语言', '/i18n/admin/**', 'POST,PUT', '/admin/i18n', 171);

INSERT INTO admin_role_permissions (role_id, permission_id)
SELECT role.id, permission.id
FROM admin_roles role
JOIN admin_permissions permission ON permission.code IN ('i18n:view', 'i18n:write')
WHERE role.code IN ('SUPER_ADMIN', 'OPERATIONS');