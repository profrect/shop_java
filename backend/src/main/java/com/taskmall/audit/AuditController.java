package com.taskmall.audit;

import com.taskmall.common.ApiResponse;
import com.taskmall.security.SecurityContext;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 后台审计接口入口，提供管理员操作日志查询能力。
 */
@RestController
@RequestMapping("/audit")
public class AuditController {

    private final AdminOperationLogService logService;

    /**
     * 注入审计服务，控制器只负责后台权限和查询入口编排。
     */
    public AuditController(AdminOperationLogService logService) {
        this.logService = logService;
    }

    /**
     * 后台查询最近操作日志，只有管理员可访问，用于追踪审核、配置和资金管理动作。
     */
    @GetMapping("/admin/operation-logs")
    public ApiResponse<List<AdminOperationLogResponse>> operationLogs() {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(logService.recentLogs());
    }
}