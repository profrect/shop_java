package com.taskmall.payment;

import com.taskmall.common.BusinessException;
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
import com.taskmall.risk.RiskControlService;
import com.taskmall.securityaccount.AccountSecurityService;
import com.taskmall.user.UserRepository;
import com.taskmall.user.UserStatus;
import com.taskmall.wallet.WalletService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * 支付与转账服务，承载站内转账、支付通道、支付订单和归集订单的业务边界。
 */
@Service
public class PaymentService {

    private final PaymentChannelRepository channelRepository;
    private final TransferOrderRepository transferOrderRepository;
    private final PaymentOrderRepository paymentOrderRepository;
    private final CollectionOrderRepository collectionOrderRepository;
    private final UserRepository userRepository;
    private final WalletService walletService;
    private final AccountSecurityService accountSecurityService;
    private final RiskControlService riskControlService;

    /**
     * 注入通道、订单、用户、安全和钱包依赖，资金动作统一委托钱包服务完成。
     */
    public PaymentService(
            PaymentChannelRepository channelRepository,
            TransferOrderRepository transferOrderRepository,
            PaymentOrderRepository paymentOrderRepository,
            CollectionOrderRepository collectionOrderRepository,
            UserRepository userRepository,
            WalletService walletService,
            AccountSecurityService accountSecurityService,
            RiskControlService riskControlService
    ) {
        this.channelRepository = channelRepository;
        this.transferOrderRepository = transferOrderRepository;
        this.paymentOrderRepository = paymentOrderRepository;
        this.collectionOrderRepository = collectionOrderRepository;
        this.userRepository = userRepository;
        this.walletService = walletService;
        this.accountSecurityService = accountSecurityService;
        this.riskControlService = riskControlService;
    }

    /**
     * 查询前台可用充值通道，关闭的通道不会出现在用户充值入口。
     */
    @Transactional(readOnly = true)
    public List<PaymentChannelResponse> rechargeChannels() {
        return channelRepository.findByEnabledTrueAndRechargeEnabledTrueOrderBySortOrderAscIdAsc().stream()
                .map(PaymentChannelResponse::from)
                .toList();
    }

    /**
     * 查询前台可用提现通道，关闭的通道不会出现在用户提现入口。
     */
    @Transactional(readOnly = true)
    public List<PaymentChannelResponse> withdrawChannels() {
        return channelRepository.findByEnabledTrueAndWithdrawEnabledTrueOrderBySortOrderAscIdAsc().stream()
                .map(PaymentChannelResponse::from)
                .toList();
    }

    /**
     * 查询后台全部支付通道，包含停用通道，便于运营恢复和审计历史配置。
     */
    @Transactional(readOnly = true)
    public List<PaymentChannelResponse> adminChannels() {
        return channelRepository.findAllByOrderBySortOrderAscIdAsc().stream()
                .map(PaymentChannelResponse::from)
                .toList();
    }

    /**
     * 新增支付通道。通道只保存公开配置和适配开关，不保存外部私钥或第三方密钥。
     */
    @Transactional
    public PaymentChannelResponse createChannel(SavePaymentChannelRequest request) {
        var channelCode = normalizeCode(request.channelCode());
        if (channelRepository.existsByChannelCode(channelCode)) {
            throw new BusinessException("PAYMENT_CHANNEL_EXISTS", "支付通道编码已存在");
        }
        var channel = new PaymentChannel();
        applyChannel(channel, request, channelCode);
        return PaymentChannelResponse.from(channelRepository.save(channel));
    }

    /**
     * 更新支付通道。更新只影响后续订单，历史订单保留创建时的通道快照。
     */
    @Transactional
    public PaymentChannelResponse updateChannel(Long channelId, SavePaymentChannelRequest request) {
        var channel = findChannel(channelId);
        var channelCode = normalizeCode(request.channelCode());
        channelRepository.findByChannelCode(channelCode)
                .filter(existing -> !existing.getId().equals(channelId))
                .ifPresent(existing -> {
                    throw new BusinessException("PAYMENT_CHANNEL_EXISTS", "支付通道编码已存在");
                });
        applyChannel(channel, request, channelCode);
        return PaymentChannelResponse.from(channelRepository.save(channel));
    }

    /**
     * 创建站内转账订单。资金密码通过后，钱包服务按固定锁顺序完成双方余额变动和流水写入。
     */
    @Transactional
    public TransferOrderResponse createTransfer(Long fromUserId, CreateTransferRequest request) {
        accountSecurityService.verifyFundPassword(fromUserId, request.fundPassword());
        riskControlService.ensureSensitiveOperationAllowed(fromUserId, "TRANSFER", true);
        ensureTransferTarget(fromUserId, request.toUserId());
        var amount = normalizePositiveAmount(request.amount());
        var order = new TransferOrder();
        order.setOrderNo(nextOrderNo("TF"));
        order.setFromUserId(fromUserId);
        order.setToUserId(request.toUserId());
        order.setAmount(amount);
        order.setStatus(TransferOrderStatus.COMPLETED);
        order.setRemark(blankToNull(request.remark()));
        var saved = transferOrderRepository.save(order);
        walletService.transferAvailableBalance(fromUserId, request.toUserId(), saved.getOrderNo(), amount);
        return TransferOrderResponse.from(saved);
    }

    /**
     * 查询当前用户转入和转出记录，前台用于核对站内资金流向。
     */
    @Transactional(readOnly = true)
    public List<TransferOrderResponse> myTransferOrders(Long userId) {
        return transferOrderRepository.findByFromUserIdOrToUserIdOrderByIdDesc(userId, userId).stream()
                .map(TransferOrderResponse::from)
                .toList();
    }

    /**
     * 后台查询全部站内转账记录，只做财务审计，不改变任何资金状态。
     */
    @Transactional(readOnly = true)
    public List<TransferOrderResponse> adminTransferOrders() {
        return transferOrderRepository.findAllByOrderByIdDesc().stream()
                .map(TransferOrderResponse::from)
                .toList();
    }

    /**
     * 后台创建支付订单框架。该订单只记录外部自动化边界，不直接进行钱包入账或扣款。
     */
    @Transactional
    public PaymentOrderResponse createPaymentOrder(CreatePaymentOrderRequest request) {
        ensureUserExists(request.userId());
        var channel = findChannel(request.channelId());
        ensureChannelSupportsOrder(channel, request.orderType());
        var amount = normalizePositiveAmount(request.amount());
        ensureAmountMeetsChannelRule(channel, request.orderType(), amount);
        var order = new PaymentOrder();
        order.setOrderNo(nextOrderNo("PO"));
        order.setUserId(request.userId());
        order.setChannelId(channel.getId());
        order.setOrderType(request.orderType());
        order.setAmount(amount);
        order.setCurrency(channel.getCurrency());
        order.setNetwork(channel.getNetwork());
        order.setAddress(blankToNull(request.address()));
        order.setTxHash(blankToNull(request.txHash()));
        order.setStatus(PaymentOrderStatus.PENDING);
        order.setAdapterStatus("MANUAL_FRAMEWORK");
        order.setRemark(blankToNull(request.remark()));
        return PaymentOrderResponse.from(paymentOrderRepository.save(order));
    }

    /**
     * 查询当前用户自己的支付订单框架记录，帮助用户查看自动化边界订单状态。
     */
    @Transactional(readOnly = true)
    public List<PaymentOrderResponse> myPaymentOrders(Long userId) {
        return paymentOrderRepository.findByUserIdOrderByIdDesc(userId).stream()
                .map(PaymentOrderResponse::from)
                .toList();
    }

    /**
     * 后台查询全部支付订单框架，用于审计自动回调和自动提现适配状态。
     */
    @Transactional(readOnly = true)
    public List<PaymentOrderResponse> adminPaymentOrders() {
        return paymentOrderRepository.findAllByOrderByIdDesc().stream()
                .map(PaymentOrderResponse::from)
                .toList();
    }

    /**
     * 后台更新支付订单状态。状态更新不触发钱包变更，真实入账仍走充值提现审核链路。
     */
    @Transactional
    public PaymentOrderResponse updatePaymentOrderStatus(Long orderId, UpdatePaymentOrderStatusRequest request) {
        var order = paymentOrderRepository.findById(orderId)
                .orElseThrow(() -> new BusinessException("PAYMENT_ORDER_NOT_FOUND", "支付订单不存在"));
        order.setStatus(request.status());
        order.setAdapterStatus(blankToNull(request.adapterStatus()));
        order.setTxHash(blankToNull(request.txHash()));
        order.setCallbackPayload(blankToNull(request.callbackPayload()));
        order.setRemark(blankToNull(request.remark()));
        if (isFinalStatus(request.status())) {
            order.setReviewedAt(Instant.now());
        }
        return PaymentOrderResponse.from(paymentOrderRepository.save(order));
    }

    /**
     * 后台创建归集订单。归集订单只记录链上资产处理计划，不生成用户钱包流水。
     */
    @Transactional
    public CollectionOrderResponse createCollectionOrder(Long adminId, CreateCollectionOrderRequest request) {
        var channel = findChannel(request.channelId());
        var amount = normalizePositiveAmount(request.amount());
        var targetAddress = blankToNull(request.targetAddress());
        if (targetAddress == null) {
            targetAddress = blankToNull(channel.getCollectionAddress());
        }
        if (targetAddress == null) {
            throw new BusinessException("COLLECTION_TARGET_REQUIRED", "请填写归集目标地址或先配置通道归集地址");
        }
        var order = new CollectionOrder();
        order.setOrderNo(nextOrderNo("CO"));
        order.setChannelId(channel.getId());
        order.setSourceAddress(request.sourceAddress().trim());
        order.setTargetAddress(targetAddress);
        order.setAmount(amount);
        order.setCurrency(channel.getCurrency());
        order.setNetwork(channel.getNetwork());
        order.setStatus(PaymentOrderStatus.PENDING);
        order.setAdapterStatus("MANUAL_FRAMEWORK");
        order.setRemark(blankToNull(request.remark()));
        order.setCreatedBy(adminId);
        return CollectionOrderResponse.from(collectionOrderRepository.save(order));
    }

    /**
     * 后台查询全部归集订单，用于审计归集来源、目标地址和处理结果。
     */
    @Transactional(readOnly = true)
    public List<CollectionOrderResponse> adminCollectionOrders() {
        return collectionOrderRepository.findAllByOrderByIdDesc().stream()
                .map(CollectionOrderResponse::from)
                .toList();
    }

    /**
     * 后台更新归集订单状态。归集处理只影响归集订单自身，不写用户钱包流水。
     */
    @Transactional
    public CollectionOrderResponse updateCollectionOrderStatus(Long orderId, UpdateCollectionOrderStatusRequest request) {
        var order = collectionOrderRepository.findById(orderId)
                .orElseThrow(() -> new BusinessException("COLLECTION_ORDER_NOT_FOUND", "归集订单不存在"));
        order.setStatus(request.status());
        order.setAdapterStatus(blankToNull(request.adapterStatus()));
        order.setTxHash(blankToNull(request.txHash()));
        order.setRemark(blankToNull(request.remark()));
        if (isFinalStatus(request.status())) {
            order.setReviewedAt(Instant.now());
        }
        return CollectionOrderResponse.from(collectionOrderRepository.save(order));
    }

    /**
     * 将后台通道请求写入实体，集中处理字符串清洗和金额规整。
     */
    private void applyChannel(PaymentChannel channel, SavePaymentChannelRequest request, String channelCode) {
        channel.setChannelCode(channelCode);
        channel.setName(request.name().trim());
        channel.setCurrency(normalizeCode(request.currency()));
        channel.setNetwork(normalizeCode(request.network()));
        channel.setDepositAddress(blankToNull(request.depositAddress()));
        channel.setCollectionAddress(blankToNull(request.collectionAddress()));
        channel.setWithdrawEnabled(request.withdrawEnabled());
        channel.setRechargeEnabled(request.rechargeEnabled());
        channel.setAutoCallbackEnabled(request.autoCallbackEnabled());
        channel.setAutoWithdrawEnabled(request.autoWithdrawEnabled());
        channel.setMinRechargeAmount(normalizeZeroOrPositiveAmount(request.minRechargeAmount()));
        channel.setMinWithdrawAmount(normalizeZeroOrPositiveAmount(request.minWithdrawAmount()));
        channel.setWithdrawFee(normalizeZeroOrPositiveAmount(request.withdrawFee()));
        channel.setSortOrder(Math.max(0, request.sortOrder()));
        channel.setEnabled(request.enabled());
        channel.setRemark(blankToNull(request.remark()));
    }

    /**
     * 查询通道，通道不存在时返回明确业务错误。
     */
    private PaymentChannel findChannel(Long channelId) {
        return channelRepository.findById(channelId)
                .orElseThrow(() -> new BusinessException("PAYMENT_CHANNEL_NOT_FOUND", "支付通道不存在"));
    }

    /**
     * 校验转账目标用户存在、正常且不是自己，避免向无效账号转账。
     */
    private void ensureTransferTarget(Long fromUserId, Long toUserId) {
        if (fromUserId.equals(toUserId)) {
            throw new BusinessException("INVALID_TRANSFER_TARGET", "不能转账给自己");
        }
        var user = userRepository.findById(toUserId)
                .orElseThrow(() -> new BusinessException("TRANSFER_TARGET_NOT_FOUND", "收款用户不存在"));
        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new BusinessException("TRANSFER_TARGET_DISABLED", "收款用户状态不可用");
        }
    }

    /**
     * 校验用户存在，支付订单框架必须绑定真实会员便于审计。
     */
    private void ensureUserExists(Long userId) {
        userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "用户不存在"));
    }

    /**
     * 校验通道是否启用并支持指定订单类型，避免在关闭通道上生成新订单。
     */
    private void ensureChannelSupportsOrder(PaymentChannel channel, PaymentOrderType orderType) {
        if (!Boolean.TRUE.equals(channel.getEnabled())) {
            throw new BusinessException("PAYMENT_CHANNEL_DISABLED", "支付通道已停用");
        }
        if (orderType == PaymentOrderType.RECHARGE && !Boolean.TRUE.equals(channel.getRechargeEnabled())) {
            throw new BusinessException("PAYMENT_CHANNEL_RECHARGE_DISABLED", "支付通道未开启充值");
        }
        if (orderType == PaymentOrderType.WITHDRAW && !Boolean.TRUE.equals(channel.getWithdrawEnabled())) {
            throw new BusinessException("PAYMENT_CHANNEL_WITHDRAW_DISABLED", "支付通道未开启提现");
        }
    }

    /**
     * 校验订单金额满足通道最小金额限制，避免生成明显不可执行的支付订单。
     */
    private void ensureAmountMeetsChannelRule(PaymentChannel channel, PaymentOrderType orderType, BigDecimal amount) {
        if (orderType == PaymentOrderType.RECHARGE && amount.compareTo(channel.getMinRechargeAmount()) < 0) {
            throw new BusinessException("RECHARGE_AMOUNT_TOO_SMALL", "充值金额低于通道最低充值金额");
        }
        if (orderType == PaymentOrderType.WITHDRAW && amount.compareTo(channel.getMinWithdrawAmount()) < 0) {
            throw new BusinessException("WITHDRAW_AMOUNT_TOO_SMALL", "提现金额低于通道最低提现金额");
        }
    }

    /**
     * 判断是否为终态，终态订单会写处理完成时间用于审计。
     */
    private boolean isFinalStatus(PaymentOrderStatus status) {
        return status == PaymentOrderStatus.COMPLETED || status == PaymentOrderStatus.FAILED || status == PaymentOrderStatus.CANCELLED;
    }

    /**
     * 校验正金额，转账、支付订单和归集订单都不允许零金额或负金额。
     */
    private BigDecimal normalizePositiveAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("INVALID_AMOUNT", "金额必须大于 0");
        }
        return amount.stripTrailingZeros();
    }

    /**
     * 校验非负金额，通道最低金额和手续费允许为零但不允许为负数。
     */
    private BigDecimal normalizeZeroOrPositiveAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("INVALID_AMOUNT", "金额不能小于 0");
        }
        return amount.stripTrailingZeros();
    }

    /**
     * 统一规范编码字段，通道编码、币种和网络都用大写存储，减少重复配置。
     */
    private String normalizeCode(String value) {
        if (value == null || value.isBlank()) {
            throw new BusinessException("INVALID_CODE", "编码不能为空");
        }
        return value.trim().toUpperCase();
    }

    /**
     * 生成业务订单号，前缀区分订单类型，随机段降低同毫秒冲突概率。
     */
    private String nextOrderNo(String prefix) {
        return prefix + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    /**
     * 将空白字符串统一转换为 null，避免空字符串和 null 混用影响展示。
     */
    private String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}