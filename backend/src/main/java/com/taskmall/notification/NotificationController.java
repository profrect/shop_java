package com.taskmall.notification;

import com.taskmall.common.ApiResponse;
import com.taskmall.notification.dto.AdminNotificationOverviewResponse;
import com.taskmall.notification.dto.NotificationOverviewResponse;
import com.taskmall.notification.dto.NotificationPopupResponse;
import com.taskmall.notification.dto.SaveNotificationPopupRequest;
import com.taskmall.notification.dto.SendStationMessageRequest;
import com.taskmall.notification.dto.StationMessageResponse;
import com.taskmall.security.SecurityContext;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 通知接口入口，提供用户站内信/弹窗读取和后台消息通知维护能力。
 */
@RestController
@RequestMapping("/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    /**
     * 注入通知服务，控制器只负责登录边界、管理员边界和接口路径编排。
     */
    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    /**
     * 查询用户通知概览，前台轮询用它展示未读消息数量和当前弹窗数量。
     */
    @GetMapping("/overview")
    public ApiResponse<NotificationOverviewResponse> overview() {
        var user = SecurityContext.requireUser();
        return ApiResponse.ok(notificationService.overview(user.id()));
    }

    /**
     * 查询当前有效公告弹窗，弹窗状态不落用户业务状态，只做运营展示。
     */
    @GetMapping("/popups")
    public ApiResponse<List<NotificationPopupResponse>> activePopups() {
        return ApiResponse.ok(notificationService.activePopups());
    }

    /**
     * 查询当前用户收件箱，包含全站广播和当前用户定向消息。
     */
    @GetMapping("/messages")
    public ApiResponse<List<StationMessageResponse>> inbox() {
        var user = SecurityContext.requireUser();
        return ApiResponse.ok(notificationService.inbox(user.id()));
    }

    /**
     * 标记当前用户某条站内信已读，重复调用保持幂等。
     */
    @PostMapping("/messages/{messageId}/read")
    public ApiResponse<StationMessageResponse> markRead(@PathVariable Long messageId) {
        var user = SecurityContext.requireUser();
        return ApiResponse.ok(notificationService.markRead(user.id(), messageId));
    }

    /**
     * 后台查询待审订单提醒，提醒实时来自订单状态统计，不创建重复提醒数据。
     */
    @GetMapping("/admin/overview")
    public ApiResponse<AdminNotificationOverviewResponse> adminOverview() {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(notificationService.adminOverview());
    }

    /**
     * 后台查询全部弹窗配置，包含停用、未开始和已过期配置。
     */
    @GetMapping("/admin/popups")
    public ApiResponse<List<NotificationPopupResponse>> adminPopups() {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(notificationService.adminPopups());
    }

    /**
     * 后台新增公告弹窗，新增后是否展示由启停和时间窗口控制。
     */
    @PostMapping("/admin/popups")
    public ApiResponse<NotificationPopupResponse> createPopup(@Valid @RequestBody SaveNotificationPopupRequest request) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(notificationService.createPopup(request));
    }

    /**
     * 后台更新公告弹窗，更新只影响前台展示，不生成站内信。
     */
    @PutMapping("/admin/popups/{popupId}")
    public ApiResponse<NotificationPopupResponse> updatePopup(
            @PathVariable Long popupId,
            @Valid @RequestBody SaveNotificationPopupRequest request
    ) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(notificationService.updatePopup(popupId, request));
    }

    /**
     * 后台删除公告弹窗，删除只移除弹窗配置，不影响站内信和业务状态。
     */
    @DeleteMapping("/admin/popups/{popupId}")
    public ApiResponse<Void> deletePopup(@PathVariable Long popupId) {
        SecurityContext.requireAdmin();
        notificationService.deletePopup(popupId);
        return ApiResponse.ok(null);
    }

    /**
     * 后台查询全部站内信，用于核对广播、定向消息和发送管理员。
     */
    @GetMapping("/admin/messages")
    public ApiResponse<List<StationMessageResponse>> adminMessages() {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(notificationService.adminMessages());
    }

    /**
     * 后台发送站内信，支持全站广播和指定会员定向消息。
     */
    @PostMapping("/admin/messages")
    public ApiResponse<StationMessageResponse> sendMessage(@Valid @RequestBody SendStationMessageRequest request) {
        var admin = SecurityContext.requireAdmin();
        return ApiResponse.ok(notificationService.sendMessage(admin.id(), request));
    }
}