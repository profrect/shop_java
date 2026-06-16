package com.taskmall.content.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 后台保存公告的请求体，运营通过它控制首页滚动通知和业务提醒。
 */
public record SaveAnnouncementRequest(
        @NotBlank @Size(max = 16) String languageCode,
        @NotBlank @Size(max = 128) String title,
        @NotBlank @Size(max = 4000) String content,
        @NotNull @Min(0) Integer sortOrder,
        @NotNull Boolean enabled
) {
}