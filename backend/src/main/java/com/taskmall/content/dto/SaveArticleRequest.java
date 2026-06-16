package com.taskmall.content.dto;

import com.taskmall.content.ContentArticleCategory;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 后台保存内容文章的请求体，运营通过它维护帮助、协议和公司介绍等静态内容。
 */
public record SaveArticleRequest(
        @NotBlank @Size(max = 16) String languageCode,
        @NotBlank @Size(max = 128) String title,
        @Size(max = 255) String summary,
        @NotBlank @Size(max = 10000) String content,
        @NotNull ContentArticleCategory category,
        @NotNull @Min(0) Integer sortOrder,
        @NotNull Boolean enabled
) {
}