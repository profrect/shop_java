package com.taskmall.checkin;

import com.taskmall.checkin.dto.CheckinConfigResponse;
import com.taskmall.checkin.dto.CheckinRecordResponse;
import com.taskmall.checkin.dto.CheckinStatusResponse;
import com.taskmall.checkin.dto.SaveCheckinConfigRequest;
import com.taskmall.common.ApiResponse;
import com.taskmall.security.SecurityContext;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 签到接口入口，提供用户每日签到和后台签到配置、记录查看能力。
 */
@RestController
@RequestMapping("/checkins")
public class CheckinController {

    private final CheckinService checkinService;

    /**
     * 注入签到服务，控制器只负责登录边界和路径编排。
     */
    public CheckinController(CheckinService checkinService) {
        this.checkinService = checkinService;
    }

    /**
     * 查询当前用户签到状态，包含今日是否已签和最近签到记录。
     */
    @GetMapping("/status")
    public ApiResponse<CheckinStatusResponse> status() {
        var user = SecurityContext.requireUser();
        return ApiResponse.ok(checkinService.status(user.id()));
    }

    /**
     * 当前用户执行今日签到，成功后奖励直接进入可用余额并写钱包流水。
     */
    @PostMapping
    public ApiResponse<CheckinRecordResponse> checkin() {
        var user = SecurityContext.requireUser();
        return ApiResponse.ok(checkinService.checkin(user.id()));
    }

    /**
     * 后台查询签到配置，管理员用它查看当前奖励金额和启停状态。
     */
    @GetMapping("/admin/config")
    public ApiResponse<CheckinConfigResponse> adminConfig() {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(checkinService.adminConfig());
    }

    /**
     * 后台保存签到配置，配置变更只影响后续签到，不回写历史记录。
     */
    @PutMapping("/admin/config")
    public ApiResponse<CheckinConfigResponse> saveConfig(@Valid @RequestBody SaveCheckinConfigRequest request) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(checkinService.saveConfig(request));
    }

    /**
     * 后台查询全部签到记录，用于核对用户签到和奖励入账情况。
     */
    @GetMapping("/admin/records")
    public ApiResponse<List<CheckinRecordResponse>> adminRecords() {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(checkinService.adminRecords());
    }
}