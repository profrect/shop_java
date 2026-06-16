package com.taskmall.task;

import com.taskmall.common.ApiResponse;
import com.taskmall.security.SecurityContext;
import com.taskmall.task.dto.SaveTaskRequest;
import com.taskmall.task.dto.SubmitTaskRequest;
import com.taskmall.task.dto.TaskRecordResponse;
import com.taskmall.task.dto.TaskResponse;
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
 * 任务接口入口，区分用户侧任务大厅和后台任务配置能力。
 */
@RestController
@RequestMapping("/tasks")
public class TaskController {

    private final TaskService taskService;

    /**
     * 注入任务服务，控制器只负责登录上下文和接口路径编排。
     */
    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    /**
     * 查询任务大厅，登录用户会附带自己的领取状态，游客只看到可领取任务配置。
     */
    @GetMapping
    public ApiResponse<List<TaskResponse>> list() {
        var userId = SecurityContext.current().map(user -> user.id()).orElse(null);
        return ApiResponse.ok(taskService.visibleTasks(userId));
    }

    /**
     * 当前用户领取任务，后端会校验 VIP 门槛、每日额度和重复领取。
     */
    @PostMapping("/{taskId}/claim")
    public ApiResponse<TaskRecordResponse> claim(@PathVariable Long taskId) {
        var user = SecurityContext.requireUser();
        return ApiResponse.ok(taskService.claimTask(user.id(), taskId));
    }

    /**
     * 当前用户提交任务，MVP 阶段提交后自动结算收益到账。
     */
    @PostMapping("/records/{recordId}/submit")
    public ApiResponse<TaskRecordResponse> submit(
            @PathVariable Long recordId,
            @Valid @RequestBody SubmitTaskRequest request
    ) {
        var user = SecurityContext.requireUser();
        return ApiResponse.ok(taskService.submitTask(user.id(), recordId, request));
    }

    /**
     * 查询当前用户任务记录，展示领取、提交和收益结算状态。
     */
    @GetMapping("/records")
    public ApiResponse<List<TaskRecordResponse>> records() {
        var user = SecurityContext.requireUser();
        return ApiResponse.ok(taskService.myRecords(user.id()));
    }

    /**
     * 后台查询全部任务配置，包含启用和停用任务。
     */
    @GetMapping("/admin")
    public ApiResponse<List<TaskResponse>> adminTasks() {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(taskService.adminTasks());
    }

    /**
     * 后台新增任务配置，新配置会立即进入任务大厅或保持停用状态。
     */
    @PostMapping("/admin")
    public ApiResponse<TaskResponse> create(@Valid @RequestBody SaveTaskRequest request) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(taskService.createTask(request));
    }

    /**
     * 后台更新任务配置，已领取记录继续按领取时快照的奖励结算。
     */
    @PutMapping("/admin/{taskId}")
    public ApiResponse<TaskResponse> update(
            @PathVariable Long taskId,
            @Valid @RequestBody SaveTaskRequest request
    ) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(taskService.updateTask(taskId, request));
    }
}