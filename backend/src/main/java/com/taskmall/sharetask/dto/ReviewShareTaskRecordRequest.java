package com.taskmall.sharetask.dto;

import jakarta.validation.constraints.Size;

/**
 * 后台审核分享任务提交记录的请求体，备注用于反馈通过或驳回原因。
 */
public record ReviewShareTaskRecordRequest(
        @Size(max = 500) String remark
) {
}