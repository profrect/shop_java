package com.taskmall.bot;

import com.taskmall.bot.dto.BotAutoReplyResponse;
import com.taskmall.bot.dto.BotConfigResponse;
import com.taskmall.bot.dto.SaveBotAutoReplyRequest;
import com.taskmall.bot.dto.SaveBotConfigRequest;
import com.taskmall.common.ApiResponse;
import com.taskmall.security.SecurityContext;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 后台机器人配置接口，提供机器人列表和自动回复规则维护能力。
 */
@RestController
@RequestMapping("/bots")
public class BotController {

    private final BotService botService;

    public BotController(BotService botService) {
        this.botService = botService;
    }

    @GetMapping("/admin/configs")
    public ApiResponse<List<BotConfigResponse>> adminBots() {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(botService.adminBots());
    }

    @PostMapping("/admin/configs")
    public ApiResponse<BotConfigResponse> createBot(@Valid @RequestBody SaveBotConfigRequest request) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(botService.createBot(request));
    }

    @PutMapping("/admin/configs/{botId}")
    public ApiResponse<BotConfigResponse> updateBot(
            @PathVariable Long botId,
            @Valid @RequestBody SaveBotConfigRequest request
    ) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(botService.updateBot(botId, request));
    }

    @DeleteMapping("/admin/configs/{botId}")
    public ApiResponse<Void> deleteBot(@PathVariable Long botId) {
        SecurityContext.requireAdmin();
        botService.deleteBot(botId);
        return ApiResponse.ok(null);
    }

    @GetMapping("/admin/auto-replies")
    public ApiResponse<List<BotAutoReplyResponse>> adminAutoReplies() {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(botService.adminAutoReplies());
    }

    @PostMapping("/admin/auto-replies")
    public ApiResponse<BotAutoReplyResponse> createAutoReply(@Valid @RequestBody SaveBotAutoReplyRequest request) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(botService.createAutoReply(request));
    }

    @PutMapping("/admin/auto-replies/{replyId}")
    public ApiResponse<BotAutoReplyResponse> updateAutoReply(
            @PathVariable Long replyId,
            @Valid @RequestBody SaveBotAutoReplyRequest request
    ) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(botService.updateAutoReply(replyId, request));
    }

    @DeleteMapping("/admin/auto-replies/{replyId}")
    public ApiResponse<Void> deleteAutoReply(@PathVariable Long replyId) {
        SecurityContext.requireAdmin();
        botService.deleteAutoReply(replyId);
        return ApiResponse.ok(null);
    }
}