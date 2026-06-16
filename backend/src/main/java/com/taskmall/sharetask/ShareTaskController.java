package com.taskmall.sharetask;

import com.taskmall.common.ApiResponse;
import com.taskmall.security.SecurityContext;
import com.taskmall.sharetask.dto.ReviewShareTaskRecordRequest;
import com.taskmall.sharetask.dto.SaveShareTaskRequest;
import com.taskmall.sharetask.dto.ShareTaskRecordResponse;
import com.taskmall.sharetask.dto.ShareTaskResponse;
import com.taskmall.sharetask.dto.SubmitShareTaskRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 分享任务接口入口，区分用户侧分享任务领取提交和后台配置审核能力。
 */
@RestController
@RequestMapping("/share-tasks")
public class ShareTaskController {

    private final ShareTaskService shareTaskService;

    /**
     * 注入分享任务服务，控制器只负责登录上下文和接口路径编排。
     */
    public ShareTaskController(ShareTaskService shareTaskService) {
        this.shareTaskService = shareTaskService;
    }

    /**
     * 查询前台分享任务列表，登录用户会附带自己的领取和审核状态。
     */
    @GetMapping
    public ApiResponse<List<ShareTaskResponse>> list() {
        var userId = SecurityContext.current().map(user -> user.id()).orElse(null);
        return ApiResponse.ok(shareTaskService.visibleTasks(userId));
    }

    /**
     * 当前用户领取分享任务，后端会校验 VIP 门槛、每日额度和重复领取。
     */
    @PostMapping("/{taskId}/claim")
    public ApiResponse<ShareTaskRecordResponse> claim(@PathVariable Long taskId) {
        var user = SecurityContext.requireUser();
        return ApiResponse.ok(shareTaskService.claimTask(user.id(), taskId));
    }

    /**
     * 当前用户提交分享凭证，提交后进入后台审核，不会立即发放奖励。
     */
    @PostMapping("/records/{recordId}/submit")
    public ApiResponse<ShareTaskRecordResponse> submit(
            @PathVariable Long recordId,
            @Valid @RequestBody SubmitShareTaskRequest request
    ) {
        var user = SecurityContext.requireUser();
        return ApiResponse.ok(shareTaskService.submitTask(user.id(), recordId, request));
    }

    /**
     * 查询当前用户分享任务记录，展示领取、提交和审核结果。
     */
    @GetMapping("/records")
    public ApiResponse<List<ShareTaskRecordResponse>> records() {
        var user = SecurityContext.requireUser();
        return ApiResponse.ok(shareTaskService.myRecords(user.id()));
    }

    /**
     * 后台查询全部分享任务配置，包含启用和停用任务。
     */
    @GetMapping("/admin")
    public ApiResponse<List<ShareTaskResponse>> adminTasks() {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(shareTaskService.adminTasks());
    }

    /**
     * 后台新增分享任务配置，新配置按状态决定是否出现在前台。
     */
    @PostMapping("/admin")
    public ApiResponse<ShareTaskResponse> create(@Valid @RequestBody SaveShareTaskRequest request) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(shareTaskService.createTask(request));
    }

    /**
     * 后台更新分享任务配置，已领取记录继续按领取时奖励快照等待审核。
     */
    @PutMapping("/admin/{taskId}")
    public ApiResponse<ShareTaskResponse> update(
            @PathVariable Long taskId,
            @Valid @RequestBody SaveShareTaskRequest request
    ) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(shareTaskService.updateTask(taskId, request));
    }

    /**
     * 后台查询分享任务提交记录，用于审核用户分享凭证和奖励发放。
     */
    @GetMapping("/admin/records")
    public ApiResponse<List<ShareTaskRecordResponse>> adminRecords() {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(shareTaskService.adminRecords());
    }

    /**
     * 后台审核通过分享任务，审核通过后奖励进入用户可用余额并写账变流水。
     */
    @PostMapping("/admin/records/{recordId}/approve")
    public ApiResponse<ShareTaskRecordResponse> approve(
            @PathVariable Long recordId,
            @Valid @RequestBody ReviewShareTaskRecordRequest request
    ) {
        var admin = SecurityContext.requireAdmin();
        return ApiResponse.ok(shareTaskService.approveRecord(admin.id(), recordId, request));
    }

    /**
     * 后台驳回分享任务，驳回只记录审核结果，不改变用户余额。
     */
    @PostMapping("/admin/records/{recordId}/reject")
    public ApiResponse<ShareTaskRecordResponse> reject(
            @PathVariable Long recordId,
            @Valid @RequestBody ReviewShareTaskRecordRequest request
    ) {
        var admin = SecurityContext.requireAdmin();
        return ApiResponse.ok(shareTaskService.rejectRecord(admin.id(), recordId, request));
    }
}