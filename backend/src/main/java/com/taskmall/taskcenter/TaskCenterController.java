package com.taskmall.taskcenter;

import com.taskmall.common.ApiResponse;
import com.taskmall.security.SecurityContext;
import com.taskmall.taskcenter.dto.AssignTaskPlanRequest;
import com.taskmall.taskcenter.dto.ReviewTaskCenterRecordRequest;
import com.taskmall.taskcenter.dto.SaveTaskCenterItemRequest;
import com.taskmall.taskcenter.dto.SaveTaskPlanRequest;
import com.taskmall.taskcenter.dto.SaveTaskProductRequest;
import com.taskmall.taskcenter.dto.SubmitTaskCenterRecordRequest;
import com.taskmall.taskcenter.dto.TaskCenterItemResponse;
import com.taskmall.taskcenter.dto.TaskCenterRecordResponse;
import com.taskmall.taskcenter.dto.TaskPlanRecordResponse;
import com.taskmall.taskcenter.dto.TaskPlanResponse;
import com.taskmall.taskcenter.dto.TaskProductResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 任务中心接口入口，区分前台任务领取提交、计划自动拉入和后台配置审核能力。
 */
@RestController
@RequestMapping("/task-center")
public class TaskCenterController {

    private final TaskCenterService taskCenterService;

    /**
     * 注入任务中心服务，控制器只负责登录上下文、管理员边界和接口路径编排。
     */
    public TaskCenterController(TaskCenterService taskCenterService) {
        this.taskCenterService = taskCenterService;
    }

    /**
     * 查询前台启用商品，商品只做展示和任务关联，不触发资金变化。
     */
    @GetMapping("/products")
    public ApiResponse<List<TaskProductResponse>> products() {
        return ApiResponse.ok(taskCenterService.visibleProducts());
    }

    /**
     * 查询前台任务中心列表，登录用户会附带自己的领取和审核状态。
     */
    @GetMapping("/items")
    public ApiResponse<List<TaskCenterItemResponse>> items() {
        var userId = SecurityContext.current().map(user -> user.id()).orElse(null);
        return ApiResponse.ok(taskCenterService.visibleItems(userId));
    }

    /**
     * 当前用户领取任务中心任务，后端会校验等级、余额门槛、每日额度和重复领取。
     */
    @PostMapping("/items/{itemId}/claim")
    public ApiResponse<TaskCenterRecordResponse> claimItem(@PathVariable Long itemId) {
        var user = SecurityContext.requireUser();
        return ApiResponse.ok(taskCenterService.claimItem(user.id(), itemId));
    }

    /**
     * 当前用户提交任务中心凭证，提交后等待后台审核，不会立即发放奖励。
     */
    @PostMapping("/records/{recordId}/submit")
    public ApiResponse<TaskCenterRecordResponse> submitRecord(
            @PathVariable Long recordId,
            @Valid @RequestBody SubmitTaskCenterRecordRequest request
    ) {
        var user = SecurityContext.requireUser();
        return ApiResponse.ok(taskCenterService.submitRecord(user.id(), recordId, request));
    }

    /**
     * 查询当前用户任务中心记录，展示领取、提交、审核和到账结果。
     */
    @GetMapping("/records")
    public ApiResponse<List<TaskCenterRecordResponse>> records() {
        var user = SecurityContext.requireUser();
        return ApiResponse.ok(taskCenterService.myRecords(user.id()));
    }

    /**
     * 查询前台启用任务计划，登录用户会附带自己的计划参与状态。
     */
    @GetMapping("/plans")
    public ApiResponse<List<TaskPlanResponse>> plans() {
        var userId = SecurityContext.current().map(user -> user.id()).orElse(null);
        return ApiResponse.ok(taskCenterService.visiblePlans(userId));
    }

    /**
     * 当前用户触发自动拉入计划，后端只生成计划记录和任务记录，不直接改余额。
     */
    @PostMapping("/plans/auto-assign")
    public ApiResponse<List<TaskPlanRecordResponse>> autoAssignPlans() {
        var user = SecurityContext.requireUser();
        return ApiResponse.ok(taskCenterService.autoAssignPlans(user.id()));
    }

    /**
     * 查询当前用户计划记录，展示计划来源、进度和完成状态。
     */
    @GetMapping("/plan-records")
    public ApiResponse<List<TaskPlanRecordResponse>> planRecords() {
        var user = SecurityContext.requireUser();
        return ApiResponse.ok(taskCenterService.myPlanRecords(user.id()));
    }

    /**
     * 后台查询全部商品配置，包含启用和停用商品。
     */
    @GetMapping("/admin/products")
    public ApiResponse<List<TaskProductResponse>> adminProducts() {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(taskCenterService.adminProducts());
    }

    /**
     * 后台新增商品配置，新商品是否展示由 enabled 字段控制。
     */
    @PostMapping("/admin/products")
    public ApiResponse<TaskProductResponse> createProduct(@Valid @RequestBody SaveTaskProductRequest request) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(taskCenterService.createProduct(request));
    }

    /**
     * 后台更新商品配置，已领取任务记录不会被回改。
     */
    @PutMapping("/admin/products/{productId}")
    public ApiResponse<TaskProductResponse> updateProduct(
            @PathVariable Long productId,
            @Valid @RequestBody SaveTaskProductRequest request
    ) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(taskCenterService.updateProduct(productId, request));
    }

    /**
     * 后台查询全部任务中心配置，包含启用和停用任务。
     */
    @GetMapping("/admin/items")
    public ApiResponse<List<TaskCenterItemResponse>> adminItems() {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(taskCenterService.adminItems());
    }

    /**
     * 后台新增任务中心任务，按状态决定是否出现在前台。
     */
    @PostMapping("/admin/items")
    public ApiResponse<TaskCenterItemResponse> createItem(@Valid @RequestBody SaveTaskCenterItemRequest request) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(taskCenterService.createItem(request));
    }

    /**
     * 后台更新任务中心任务，已领取记录继续按领取时快照奖励审核。
     */
    @PutMapping("/admin/items/{itemId}")
    public ApiResponse<TaskCenterItemResponse> updateItem(
            @PathVariable Long itemId,
            @Valid @RequestBody SaveTaskCenterItemRequest request
    ) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(taskCenterService.updateItem(itemId, request));
    }

    /**
     * 后台查询任务中心提交记录，用于审核商品、视频和 VA 任务凭证。
     */
    @GetMapping("/admin/records")
    public ApiResponse<List<TaskCenterRecordResponse>> adminRecords() {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(taskCenterService.adminRecords());
    }

    /**
     * 后台审核通过任务中心记录，通过后奖励进入用户可用余额并写账变流水。
     */
    @PostMapping("/admin/records/{recordId}/approve")
    public ApiResponse<TaskCenterRecordResponse> approveRecord(
            @PathVariable Long recordId,
            @Valid @RequestBody ReviewTaskCenterRecordRequest request
    ) {
        var admin = SecurityContext.requireAdmin();
        return ApiResponse.ok(taskCenterService.approveRecord(admin.id(), recordId, request));
    }

    /**
     * 后台驳回任务中心记录，驳回只记录审核结果，不改变用户余额。
     */
    @PostMapping("/admin/records/{recordId}/reject")
    public ApiResponse<TaskCenterRecordResponse> rejectRecord(
            @PathVariable Long recordId,
            @Valid @RequestBody ReviewTaskCenterRecordRequest request
    ) {
        var admin = SecurityContext.requireAdmin();
        return ApiResponse.ok(taskCenterService.rejectRecord(admin.id(), recordId, request));
    }

    /**
     * 后台查询全部任务计划，包含启用、停用和自动拉入配置。
     */
    @GetMapping("/admin/plans")
    public ApiResponse<List<TaskPlanResponse>> adminPlans() {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(taskCenterService.adminPlans());
    }

    /**
     * 后台新增任务计划，计划只定义任务组合和拉入规则。
     */
    @PostMapping("/admin/plans")
    public ApiResponse<TaskPlanResponse> createPlan(@Valid @RequestBody SaveTaskPlanRequest request) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(taskCenterService.createPlan(request));
    }

    /**
     * 后台更新任务计划，任务组合整体替换，只影响后续拉入。
     */
    @PutMapping("/admin/plans/{planId}")
    public ApiResponse<TaskPlanResponse> updatePlan(
            @PathVariable Long planId,
            @Valid @RequestBody SaveTaskPlanRequest request
    ) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(taskCenterService.updatePlan(planId, request));
    }

    /**
     * 后台人工把用户拉入任务计划，只生成计划记录和任务记录，不直接发放奖励。
     */
    @PostMapping("/admin/plans/{planId}/assign")
    public ApiResponse<TaskPlanRecordResponse> assignPlan(
            @PathVariable Long planId,
            @Valid @RequestBody AssignTaskPlanRequest request
    ) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(taskCenterService.assignPlan(planId, request));
    }

    /**
     * 后台查询全部计划记录，用于审计计划来源和进度。
     */
    @GetMapping("/admin/plan-records")
    public ApiResponse<List<TaskPlanRecordResponse>> adminPlanRecords() {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(taskCenterService.adminPlanRecords());
    }
}