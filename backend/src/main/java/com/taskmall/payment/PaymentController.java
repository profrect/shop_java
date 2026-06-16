package com.taskmall.payment;

import com.taskmall.common.ApiResponse;
import com.taskmall.payment.dto.CollectionOrderResponse;
import com.taskmall.payment.dto.CreateCollectionOrderRequest;
import com.taskmall.payment.dto.CreatePaymentOrderRequest;
import com.taskmall.payment.dto.CreateTransferRequest;
import com.taskmall.payment.dto.PaymentChannelResponse;
import com.taskmall.payment.dto.PaymentOrderResponse;
import com.taskmall.payment.dto.SavePaymentChannelRequest;
import com.taskmall.payment.dto.TransferOrderResponse;
import com.taskmall.payment.dto.UpdateCollectionOrderStatusRequest;
import com.taskmall.payment.dto.UpdatePaymentOrderStatusRequest;
import com.taskmall.security.SecurityContext;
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
 * 支付、转账和归集接口入口，区分用户侧站内转账和后台支付通道管理能力。
 */
@RestController
@RequestMapping("/payment")
public class PaymentController {

    private final PaymentService paymentService;

    /**
     * 注入支付服务，控制器只负责登录上下文和前后台路径编排。
     */
    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    /**
     * 查询前台可用充值通道，用户提交充值前可查看网络、地址和金额限制。
     */
    @GetMapping("/channels/recharge")
    public ApiResponse<List<PaymentChannelResponse>> rechargeChannels() {
        return ApiResponse.ok(paymentService.rechargeChannels());
    }

    /**
     * 查询前台可用提现通道，用户提交提现前可查看网络和最小金额。
     */
    @GetMapping("/channels/withdraw")
    public ApiResponse<List<PaymentChannelResponse>> withdrawChannels() {
        return ApiResponse.ok(paymentService.withdrawChannels());
    }

    /**
     * 当前用户创建站内转账，资金密码校验后由钱包服务完成双方账变。
     */
    @PostMapping("/transfers")
    public ApiResponse<TransferOrderResponse> createTransfer(@Valid @RequestBody CreateTransferRequest request) {
        var user = SecurityContext.requireUser();
        return ApiResponse.ok(paymentService.createTransfer(user.id(), request));
    }

    /**
     * 当前用户查询自己的站内转账记录，包含转出和转入两类订单。
     */
    @GetMapping("/transfers")
    public ApiResponse<List<TransferOrderResponse>> myTransferOrders() {
        var user = SecurityContext.requireUser();
        return ApiResponse.ok(paymentService.myTransferOrders(user.id()));
    }

    /**
     * 当前用户查询自己的支付订单框架记录，展示自动化适配边界状态。
     */
    @GetMapping("/orders")
    public ApiResponse<List<PaymentOrderResponse>> myPaymentOrders() {
        var user = SecurityContext.requireUser();
        return ApiResponse.ok(paymentService.myPaymentOrders(user.id()));
    }

    /**
     * 后台查询全部支付通道配置，包含停用通道。
     */
    @GetMapping("/admin/channels")
    public ApiResponse<List<PaymentChannelResponse>> adminChannels() {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(paymentService.adminChannels());
    }

    /**
     * 后台新增支付通道，保存公开参数和自动化适配开关。
     */
    @PostMapping("/admin/channels")
    public ApiResponse<PaymentChannelResponse> createChannel(@Valid @RequestBody SavePaymentChannelRequest request) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(paymentService.createChannel(request));
    }

    /**
     * 后台更新支付通道，更新只影响后续新订单。
     */
    @PutMapping("/admin/channels/{channelId}")
    public ApiResponse<PaymentChannelResponse> updateChannel(
            @PathVariable Long channelId,
            @Valid @RequestBody SavePaymentChannelRequest request
    ) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(paymentService.updateChannel(channelId, request));
    }

    /**
     * 后台查询全部站内转账订单，用于财务审计。
     */
    @GetMapping("/admin/transfers")
    public ApiResponse<List<TransferOrderResponse>> adminTransferOrders() {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(paymentService.adminTransferOrders());
    }

    /**
     * 后台创建支付订单框架，订单本身不触发钱包入账或扣款。
     */
    @PostMapping("/admin/orders")
    public ApiResponse<PaymentOrderResponse> createPaymentOrder(@Valid @RequestBody CreatePaymentOrderRequest request) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(paymentService.createPaymentOrder(request));
    }

    /**
     * 后台查询全部支付订单框架，用于核对自动回调和自动提现边界。
     */
    @GetMapping("/admin/orders")
    public ApiResponse<List<PaymentOrderResponse>> adminPaymentOrders() {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(paymentService.adminPaymentOrders());
    }

    /**
     * 后台更新支付订单状态，状态更新不直接改变用户余额。
     */
    @PutMapping("/admin/orders/{orderId}/status")
    public ApiResponse<PaymentOrderResponse> updatePaymentOrderStatus(
            @PathVariable Long orderId,
            @Valid @RequestBody UpdatePaymentOrderStatusRequest request
    ) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(paymentService.updatePaymentOrderStatus(orderId, request));
    }

    /**
     * 后台创建归集订单，归集订单只记录链上资产处理计划和审计信息。
     */
    @PostMapping("/admin/collection-orders")
    public ApiResponse<CollectionOrderResponse> createCollectionOrder(@Valid @RequestBody CreateCollectionOrderRequest request) {
        var admin = SecurityContext.requireAdmin();
        return ApiResponse.ok(paymentService.createCollectionOrder(admin.id(), request));
    }

    /**
     * 后台查询全部归集订单，用于追踪归集来源、目标和状态。
     */
    @GetMapping("/admin/collection-orders")
    public ApiResponse<List<CollectionOrderResponse>> adminCollectionOrders() {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(paymentService.adminCollectionOrders());
    }

    /**
     * 后台更新归集订单状态，归集处理不影响用户钱包账务。
     */
    @PutMapping("/admin/collection-orders/{orderId}/status")
    public ApiResponse<CollectionOrderResponse> updateCollectionOrderStatus(
            @PathVariable Long orderId,
            @Valid @RequestBody UpdateCollectionOrderStatusRequest request
    ) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(paymentService.updateCollectionOrderStatus(orderId, request));
    }
}