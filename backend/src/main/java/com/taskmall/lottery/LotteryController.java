package com.taskmall.lottery;

import com.taskmall.common.ApiResponse;
import com.taskmall.lottery.dto.DesignateLotteryPrizeRequest;
import com.taskmall.lottery.dto.LotteryConfigResponse;
import com.taskmall.lottery.dto.LotteryDesignatedPrizeResponse;
import com.taskmall.lottery.dto.LotteryPrizeResponse;
import com.taskmall.lottery.dto.LotteryRecordResponse;
import com.taskmall.lottery.dto.LotteryStatusResponse;
import com.taskmall.lottery.dto.SaveLotteryConfigRequest;
import com.taskmall.lottery.dto.SaveLotteryPrizeRequest;
import com.taskmall.security.SecurityContext;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 抽奖接口入口，区分用户侧免费抽奖和后台配置、奖品、记录、指定中奖能力。
 */
@RestController
@RequestMapping("/lottery")
public class LotteryController {

    private final LotteryService lotteryService;

    /**
     * 注入抽奖服务，控制器只负责登录边界、管理员边界和接口路径编排。
     */
    public LotteryController(LotteryService lotteryService) {
        this.lotteryService = lotteryService;
    }

    /**
     * 查询当前用户抽奖状态，包含每日次数、可见奖池和最近抽奖记录。
     */
    @GetMapping("/status")
    public ApiResponse<LotteryStatusResponse> status() {
        var user = SecurityContext.requireUser();
        return ApiResponse.ok(lotteryService.status(user.id()));
    }

    /**
     * 当前用户执行免费抽奖，后端会校验每日次数、奖品库存并按奖品类型决定是否入账。
     */
    @PostMapping("/draw")
    public ApiResponse<LotteryRecordResponse> draw() {
        var user = SecurityContext.requireUser();
        return ApiResponse.ok(lotteryService.draw(user.id()));
    }

    /**
     * 后台查询抽奖全局配置，管理员用它查看入口启停和每日免费次数。
     */
    @GetMapping("/admin/config")
    public ApiResponse<LotteryConfigResponse> adminConfig() {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(lotteryService.adminConfig());
    }

    /**
     * 后台保存抽奖全局配置，配置变更只影响后续抽奖，不回写历史记录。
     */
    @PutMapping("/admin/config")
    public ApiResponse<LotteryConfigResponse> saveConfig(@Valid @RequestBody SaveLotteryConfigRequest request) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(lotteryService.saveConfig(request));
    }

    /**
     * 后台查询全部奖品配置，包含启用、停用和库存信息。
     */
    @GetMapping("/admin/prizes")
    public ApiResponse<List<LotteryPrizeResponse>> adminPrizes() {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(lotteryService.adminPrizes());
    }

    /**
     * 后台新增奖品配置，新奖品按启停状态决定是否进入前台奖池。
     */
    @PostMapping("/admin/prizes")
    public ApiResponse<LotteryPrizeResponse> createPrize(@Valid @RequestBody SaveLotteryPrizeRequest request) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(lotteryService.createPrize(request));
    }

    /**
     * 后台更新奖品配置，奖品行锁会避免配置更新和库存扣减互相覆盖。
     */
    @PutMapping("/admin/prizes/{prizeId}")
    public ApiResponse<LotteryPrizeResponse> updatePrize(
            @PathVariable Long prizeId,
            @Valid @RequestBody SaveLotteryPrizeRequest request
    ) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(lotteryService.updatePrize(prizeId, request));
    }

    /**
     * 后台指定用户下一次中奖，指定记录会在用户下一次抽奖时被消费。
     */
    @PostMapping("/admin/designated-prizes")
    public ApiResponse<LotteryDesignatedPrizeResponse> designatePrize(@Valid @RequestBody DesignateLotteryPrizeRequest request) {
        var admin = SecurityContext.requireAdmin();
        return ApiResponse.ok(lotteryService.designatePrize(admin.id(), request));
    }

    /**
     * 后台查询指定中奖记录，用于核对指定记录是否已经被用户抽奖消费。
     */
    @GetMapping("/admin/designated-prizes")
    public ApiResponse<List<LotteryDesignatedPrizeResponse>> adminDesignatedPrizes() {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(lotteryService.adminDesignatedPrizes());
    }

    /**
     * 后台查询全部抽奖记录，用于核对中奖结果、指定中奖和余额奖品入账业务号。
     */
    @GetMapping("/admin/records")
    public ApiResponse<List<LotteryRecordResponse>> adminRecords() {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(lotteryService.adminRecords());
    }
}