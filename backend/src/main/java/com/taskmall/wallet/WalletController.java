package com.taskmall.wallet;

import com.taskmall.common.ApiResponse;
import com.taskmall.security.SecurityContext;
import com.taskmall.wallet.dto.CreateRechargeRequest;
import com.taskmall.wallet.dto.CreateWithdrawRequest;
import com.taskmall.wallet.dto.ReviewWalletOrderRequest;
import com.taskmall.wallet.dto.WalletOverview;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 钱包接口入口，区分用户侧资金操作和后台审核操作。
 */
@RestController
@RequestMapping("/wallet")
public class WalletController {

    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    /**
     * 获取当前登录用户的钱包余额概览。
     */
    @GetMapping("/overview")
    public ApiResponse<WalletOverview> overview() {
        var user = SecurityContext.requireUser();
        return ApiResponse.ok(walletService.overview(user.id()));
    }

    /**
     * 用户提交充值订单，等待后台审核后入账。
     */
    @PostMapping("/recharge-orders")
    public ApiResponse<RechargeOrder> createRechargeOrder(@Valid @RequestBody CreateRechargeRequest request) {
        var user = SecurityContext.requireUser();
        return ApiResponse.ok(walletService.createRechargeOrder(user.id(), request));
    }

    /**
     * 用户查看自己的充值订单记录。
     */
    @GetMapping("/recharge-orders")
    public ApiResponse<List<RechargeOrder>> rechargeOrders() {
        var user = SecurityContext.requireUser();
        return ApiResponse.ok(walletService.rechargeOrders(user.id()));
    }

    /**
     * 用户提交提现订单，提交后立即冻结对应金额。
     */
    @PostMapping("/withdraw-orders")
    public ApiResponse<WithdrawOrder> createWithdrawOrder(@Valid @RequestBody CreateWithdrawRequest request) {
        var user = SecurityContext.requireUser();
        return ApiResponse.ok(walletService.createWithdrawOrder(user.id(), request));
    }

    /**
     * 用户查看自己的提现订单记录。
     */
    @GetMapping("/withdraw-orders")
    public ApiResponse<List<WithdrawOrder>> withdrawOrders() {
        var user = SecurityContext.requireUser();
        return ApiResponse.ok(walletService.withdrawOrders(user.id()));
    }

    /**
     * 用户查看自己的账变流水，用于核对余额变化。
     */
    @GetMapping("/ledgers")
    public ApiResponse<List<WalletLedger>> ledgers() {
        var user = SecurityContext.requireUser();
        return ApiResponse.ok(walletService.ledgers(user.id()));
    }

    /**
     * 后台查看全部充值订单。
     */
    @GetMapping("/admin/recharge-orders")
    public ApiResponse<List<RechargeOrder>> adminRechargeOrders() {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(walletService.allRechargeOrders());
    }

    /**
     * 后台查看全部提现订单。
     */
    @GetMapping("/admin/withdraw-orders")
    public ApiResponse<List<WithdrawOrder>> adminWithdrawOrders() {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(walletService.allWithdrawOrders());
    }

    /**
     * 后台审核通过充值订单，触发用户余额入账。
     */
    @PostMapping("/admin/recharge-orders/{orderId}/approve")
    public ApiResponse<RechargeOrder> approveRechargeOrder(
            @PathVariable Long orderId,
            @Valid @RequestBody ReviewWalletOrderRequest request
    ) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(walletService.approveRechargeOrder(orderId, request));
    }

    /**
     * 后台驳回充值订单，不改变用户余额。
     */
    @PostMapping("/admin/recharge-orders/{orderId}/reject")
    public ApiResponse<RechargeOrder> rejectRechargeOrder(
            @PathVariable Long orderId,
            @Valid @RequestBody ReviewWalletOrderRequest request
    ) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(walletService.rejectRechargeOrder(orderId, request));
    }

    /**
     * 后台审核通过提现订单，扣减申请阶段冻结的金额。
     */
    @PostMapping("/admin/withdraw-orders/{orderId}/approve")
    public ApiResponse<WithdrawOrder> approveWithdrawOrder(
            @PathVariable Long orderId,
            @Valid @RequestBody ReviewWalletOrderRequest request
    ) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(walletService.approveWithdrawOrder(orderId, request));
    }

    /**
     * 后台驳回提现订单，将冻结金额退回可用余额。
     */
    @PostMapping("/admin/withdraw-orders/{orderId}/reject")
    public ApiResponse<WithdrawOrder> rejectWithdrawOrder(
            @PathVariable Long orderId,
            @Valid @RequestBody ReviewWalletOrderRequest request
    ) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(walletService.rejectWithdrawOrder(orderId, request));
    }
}