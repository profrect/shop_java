package com.taskmall.content.dto;

/**
 * 系统配置响应模型，后台按配置键维护站点名称、客服入口、公司信息和协议入口。
 */
public record SystemConfigResponse(
        String configKey,
        String configValue,
        String description
) {
}