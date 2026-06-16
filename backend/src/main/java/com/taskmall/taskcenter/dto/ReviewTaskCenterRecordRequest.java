package com.taskmall.taskcenter.dto;

import jakarta.validation.constraints.Size;

/**
 * 后台审核任务中心提交记录的请求体。
 */
public record ReviewTaskCenterRecordRequest(
        @Size(max = 500) String remark
) {
}