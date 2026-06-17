package com.taskmall.bot.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 后台保存自动回复规则请求，关键词必填，回复内容和图片至少配置一项。
 */
public record SaveBotAutoReplyRequest(
        Long botId,
        @NotBlank @Size(max = 128) String keyword,
        @Size(max = 512) String imageUrl,
        @Size(max = 4000) String replyContent,
        Integer sortOrder,
        Boolean enabled
) {
}