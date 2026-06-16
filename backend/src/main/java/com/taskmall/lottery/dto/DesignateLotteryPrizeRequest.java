package com.taskmall.lottery.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 后台指定用户下一次中奖的请求体。
 */
public record DesignateLotteryPrizeRequest(
        @NotNull Long userId,
        @NotNull Long prizeId,
        @Size(max = 500) String remark
) {
}