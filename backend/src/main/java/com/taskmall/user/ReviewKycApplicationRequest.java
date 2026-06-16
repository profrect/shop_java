package com.taskmall.user;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 后台审核实名申请的请求体，审核结论会同步更新用户实名状态。
 */
public record ReviewKycApplicationRequest(
        @NotNull KycStatus status,
        @Size(max = 255) String remark
) {
}