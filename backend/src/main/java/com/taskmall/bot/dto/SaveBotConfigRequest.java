package com.taskmall.bot.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 后台保存机器人配置请求。更新时 token 为空代表保留原 Token。
 */
public record SaveBotConfigRequest(
        @NotBlank @Size(max = 128) String name,
        @Size(max = 128) String username,
        @Size(max = 512) String token,
        @Size(max = 512) String webhookUrl,
        @Size(max = 2000) String description,
        @Size(max = 500) String remark,
        Boolean enabled
) {
}