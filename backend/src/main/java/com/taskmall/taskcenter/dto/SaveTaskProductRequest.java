package com.taskmall.taskcenter.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * 后台创建或更新任务商品的请求体。
 */
public record SaveTaskProductRequest(
        @NotBlank @Size(max = 128) String name,
        @Size(max = 2000) String description,
        @Size(max = 500) String imageUrl,
        @NotNull @DecimalMin("0.00000000") BigDecimal price,
        @NotNull @Min(0) Integer sortOrder,
        @NotNull Boolean enabled
) {
}