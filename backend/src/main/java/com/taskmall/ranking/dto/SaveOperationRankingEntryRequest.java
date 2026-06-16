package com.taskmall.ranking.dto;

import com.taskmall.ranking.RankingType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * 后台保存运营榜单展示数据的请求体，运营数据不进入钱包和任务结算。
 */
public record SaveOperationRankingEntryRequest(
        @NotNull RankingType rankingType,
        @NotBlank @Size(max = 128) String displayName,
        @NotNull @DecimalMin("0.00000000") BigDecimal amount,
        @NotNull @Min(0) Integer sortOrder,
        @NotNull Boolean enabled,
        @Size(max = 500) String remark
) {
}