package com.taskmall.vip;

import com.taskmall.common.ApiResponse;
import com.taskmall.security.SecurityContext;
import com.taskmall.vip.dto.PurchaseVipRequest;
import com.taskmall.vip.dto.SaveVipLevelRequest;
import com.taskmall.vip.dto.VipLevelResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * VIP 接口入口，提供权益展示和用户升级购买。
 */
@RestController
@RequestMapping("/vip")
public class VipController {

    private final VipService vipService;

    /**
     * 注入 VIP 服务，控制器保持轻量的接口编排职责。
     */
    public VipController(VipService vipService) {
        this.vipService = vipService;
    }

    /**
     * 查询 VIP 等级权益，登录用户会看到当前等级和可购买状态。
     */
    @GetMapping("/levels")
    public ApiResponse<List<VipLevelResponse>> levels() {
        var userId = SecurityContext.current().map(user -> user.id()).orElse(null);
        return ApiResponse.ok(vipService.enabledLevels(userId));
    }

    /**
     * 后台查询全部 VIP 等级配置，包含停用等级，便于运营维护完整等级体系。
     */
    @GetMapping("/admin/levels")
    public ApiResponse<List<VipLevelResponse>> adminLevels() {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(vipService.adminLevels());
    }

    /**
     * 后台保存 VIP 等级配置，价格、每日额度、收益系数和启停状态统一由后端校验落库。
     */
    @PostMapping("/admin/levels")
    public ApiResponse<VipLevelResponse> saveLevel(@Valid @RequestBody SaveVipLevelRequest request) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(vipService.saveLevel(request));
    }

    /**
     * 当前用户购买更高 VIP 等级，扣款和等级变更由后端事务保证一致。
     */
    @PostMapping("/purchase")
    public ApiResponse<VipLevelResponse> purchase(@Valid @RequestBody PurchaseVipRequest request) {
        var user = SecurityContext.requireUser();
        return ApiResponse.ok(vipService.purchase(user.id(), request.levelNo()));
    }
}