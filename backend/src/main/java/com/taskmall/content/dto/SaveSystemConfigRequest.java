package com.taskmall.content.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 后台保存系统配置的请求体，配置键固定用于避免前端随意新增无法识别的配置项。
 */
public record SaveSystemConfigRequest(
        @NotBlank @Size(max = 96) String configKey,
        @Size(max = 10000) String configValue
) {
}