package com.taskmall.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 启动期管理员初始化配置。默认只服务本地开发和沙箱部署，正式环境应通过环境变量覆盖账号和密码。
 */
@ConfigurationProperties(prefix = "app.admin.bootstrap")
public record AdminBootstrapProperties(
        boolean enabled,
        String account,
        String password
) {
}