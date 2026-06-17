package com.taskmall.wallet;

import com.taskmall.common.BusinessException;
import com.taskmall.risk.RiskControlService;
import com.taskmall.securityaccount.AccountSecurityService;
import com.taskmall.user.KycStatus;
import com.taskmall.user.UserRepository;
import com.taskmall.wallet.dto.CreateRechargeRequest;
import com.taskmall.wallet.dto.CreateWithdrawRequest;
import com.taskmall.wallet.dto.ReviewWalletOrderRequest;
import com.taskmall.wallet.dto.WalletOverview;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * 钱包业务服务，统一承载余额、冻结金额、订单审核和账变流水的一致性处理。
 */
@Service
public class WalletService {

    private final UserWalletRepository walletRepository;
    private final UserRepository userRepository;
    private final RechargeOrderRepository rechargeOrderRepository;
    private final WithdrawOrderRepository withdrawOrderRepository;
    private final WalletLedgerRepository ledgerRepository;
    private final AccountSecurityService accountSecurityService;
    private final RiskControlService riskControlService;

    /**
     * 注入钱包、用户、订单和账变依赖，资金操作统一在服务层完成事务和风控编排。
     */
    public WalletService(
            UserWalletRepository walletRepository,
            UserRepository userRepository,
            RechargeOrderRepository rechargeOrderRepository,
            WithdrawOrderRepository withdrawOrderRepository,
            WalletLedgerRepository ledgerRepository,
            AccountSecurityService accountSecurityService,
            RiskControlService riskControlService
    ) {
        this.walletRepository = walletRepository;
        this.userRepository = userRepository;
        this.rechargeOrderRepository = rechargeOrderRepository;
        this.withdrawOrderRepository = withdrawOrderRepository;
        this.ledgerRepository = ledgerRepository;
        this.accountSecurityService = accountSecurityService;
        this.riskControlService = riskControlService;
    }

    /**
     * 读取用户钱包概览，作为前台余额卡片和资金入口的统一数据源。
     */
    @Transactional(readOnly = true)
    public WalletOverview overview(Long userId) {
        return walletRepository.findByUserId(userId)
                .map(wallet -> new WalletOverview(
                        wallet.getCurrency(),
                        wallet.getAvailableBalance(),
                        wallet.getFrozenBalance()
                ))
                .orElseThrow(() -> new BusinessException("WALLET_NOT_FOUND", "钱包不存在"));
    }

    /**
     * 创建充值订单。充值在用户提交阶段不改余额，只等待后台审核通过后入账。
     */
    @Transactional
    public RechargeOrder createRechargeOrder(Long userId, CreateRechargeRequest request) {
        var order = new RechargeOrder();
        order.setOrderNo(nextOrderNo("RC"));
        order.setUserId(userId);
        order.setAmount(normalizeAmount(request.amount()));
        order.setNetwork(request.network());
        order.setTxHash(blankToNull(request.txHash()));
        order.setRemark(blankToNull(request.remark()));
        return rechargeOrderRepository.save(order);
    }

    /**
     * 创建提现订单。提现申请先校验资金密码和实名状态，再冻结可用余额，避免未授权资金动作进入出款流程。
     */
    @Transactional
    public WithdrawOrder createWithdrawOrder(Long userId, CreateWithdrawRequest request) {
        accountSecurityService.verifyFundPassword(userId, request.fundPassword());
        riskControlService.ensureSensitiveOperationAllowed(userId, "WITHDRAW", true);
        ensureWithdrawAllowed(userId);
        var amount = normalizeAmount(request.amount());
        var wallet = lockWallet(userId);
        if (wallet.getAvailableBalance().compareTo(amount) < 0) {
            throw new BusinessException("INSUFFICIENT_BALANCE", "可用余额不足");
        }

        var order = new WithdrawOrder();
        order.setOrderNo(nextOrderNo("WD"));
        order.setUserId(userId);
        order.setAmount(amount);
        order.setNetwork(request.network());
        order.setAddress(request.address());
        order.setRemark(blankToNull(request.remark()));

        // 提现申请阶段只从可用余额转入冻结余额，真实扣减发生在审核通过时。
        wallet.setAvailableBalance(wallet.getAvailableBalance().subtract(amount));
        wallet.setFrozenBalance(wallet.getFrozenBalance().add(amount));
        walletRepository.save(wallet);

        writeLedger(
                wallet,
                WalletTransactionType.WITHDRAW_FREEZE,
                order.getOrderNo(),
                WalletLedgerDirection.FREEZE,
                amount,
                "提现申请冻结"
        );

        return withdrawOrderRepository.save(order);
    }

    /**
     * 锁定用户钱包并读取可用余额，任务领取门槛和资金变动共用钱包行锁，避免并发提现或扣款导致准入口径失真。
     */
    @Transactional
    public BigDecimal lockedAvailableBalance(Long userId) {
        return lockWallet(userId).getAvailableBalance();
    }

    /**
     * 查询当前用户的充值订单，用于前台充值记录。
     */
    @Transactional(readOnly = true)
    public List<RechargeOrder> rechargeOrders(Long userId) {
        return rechargeOrderRepository.findByUserIdOrderByIdDesc(userId);
    }

    /**
     * 查询当前用户的提现订单，用于前台提现记录。
     */
    @Transactional(readOnly = true)
    public List<WithdrawOrder> withdrawOrders(Long userId) {
        return withdrawOrderRepository.findByUserIdOrderByIdDesc(userId);
    }

    /**
     * 查询当前用户的账变流水，用于核对每次余额变化的来源。
     */
    @Transactional(readOnly = true)
    public List<WalletLedger> ledgers(Long userId) {
        return ledgerRepository.findByUserIdOrderByIdDesc(userId);
    }

    /**
     * 查询全部充值订单，供后台账单管理审核使用。
     */
    @Transactional(readOnly = true)
    public List<RechargeOrder> allRechargeOrders() {
        return rechargeOrderRepository.findAllByOrderByIdDesc();
    }

    /**
     * 查询全部提现订单，供后台账单管理审核使用。
     */
    @Transactional(readOnly = true)
    public List<WithdrawOrder> allWithdrawOrders() {
        return withdrawOrderRepository.findAllByOrderByIdDesc();
    }

    /**
     * 审核通过充值订单。订单、钱包和账变必须在同一事务内完成，避免入账后缺流水。
     */
    @Transactional
    public RechargeOrder approveRechargeOrder(Long orderId, ReviewWalletOrderRequest request) {
        var order = lockRechargeOrder(orderId);
        ensurePending(order.getStatus());

        var wallet = lockWallet(order.getUserId());
        wallet.setAvailableBalance(wallet.getAvailableBalance().add(order.getAmount()));
        walletRepository.save(wallet);

        order.setStatus(WalletOrderStatus.APPROVED);
        order.setReviewRemark(blankToNull(request.remark()));
        order.setReviewedAt(Instant.now());

        writeLedger(
                wallet,
                WalletTransactionType.RECHARGE_APPROVED,
                order.getOrderNo(),
                WalletLedgerDirection.IN,
                order.getAmount(),
                "充值审核通过"
        );

        return rechargeOrderRepository.save(order);
    }

    /**
     * 驳回充值订单。充值未入账，因此只更新订单状态，不产生余额变化。
     */
    @Transactional
    public RechargeOrder rejectRechargeOrder(Long orderId, ReviewWalletOrderRequest request) {
        var order = lockRechargeOrder(orderId);
        ensurePending(order.getStatus());
        order.setStatus(WalletOrderStatus.REJECTED);
        order.setReviewRemark(blankToNull(request.remark()));
        order.setReviewedAt(Instant.now());
        return rechargeOrderRepository.save(order);
    }

    /**
     * 审核通过提现订单。通过时只扣减冻结余额，因为可用余额已在申请阶段转入冻结余额。
     */
    @Transactional
    public WithdrawOrder approveWithdrawOrder(Long orderId, ReviewWalletOrderRequest request) {
        var order = lockWithdrawOrder(orderId);
        ensurePending(order.getStatus());

        var wallet = lockWallet(order.getUserId());
        if (wallet.getFrozenBalance().compareTo(order.getAmount()) < 0) {
            throw new BusinessException("FROZEN_BALANCE_INVALID", "冻结余额不足");
        }

        wallet.setFrozenBalance(wallet.getFrozenBalance().subtract(order.getAmount()));
        walletRepository.save(wallet);

        order.setStatus(WalletOrderStatus.APPROVED);
        order.setReviewRemark(blankToNull(request.remark()));
        order.setReviewedAt(Instant.now());

        writeLedger(
                wallet,
                WalletTransactionType.WITHDRAW_APPROVED,
                order.getOrderNo(),
                WalletLedgerDirection.OUT,
                order.getAmount(),
                "提现审核通过"
        );

        return withdrawOrderRepository.save(order);
    }

    /**
     * 驳回提现订单。驳回时冻结余额回到可用余额，确保用户资金可再次使用。
     */
    @Transactional
    public WithdrawOrder rejectWithdrawOrder(Long orderId, ReviewWalletOrderRequest request) {
        var order = lockWithdrawOrder(orderId);
        ensurePending(order.getStatus());

        var wallet = lockWallet(order.getUserId());
        if (wallet.getFrozenBalance().compareTo(order.getAmount()) < 0) {
            throw new BusinessException("FROZEN_BALANCE_INVALID", "冻结余额不足");
        }

        wallet.setFrozenBalance(wallet.getFrozenBalance().subtract(order.getAmount()));
        wallet.setAvailableBalance(wallet.getAvailableBalance().add(order.getAmount()));
        walletRepository.save(wallet);

        order.setStatus(WalletOrderStatus.REJECTED);
        order.setReviewRemark(blankToNull(request.remark()));
        order.setReviewedAt(Instant.now());

        writeLedger(
                wallet,
                WalletTransactionType.WITHDRAW_REJECTED,
                order.getOrderNo(),
                WalletLedgerDirection.UNFREEZE,
                order.getAmount(),
                "提现审核驳回解冻"
        );

        return withdrawOrderRepository.save(order);
    }

    /**
     * 任务收益入账。幂等依赖账变唯一键，同一个任务记录只能产生一次收益流水。
     */
    @Transactional
    public void creditTaskReward(Long userId, String bizNo, BigDecimal amount) {
        var normalizedAmount = normalizeAmount(amount);
        if (ledgerRepository.existsByBizTypeAndBizNo(WalletTransactionType.TASK_REWARD.name(), bizNo)) {
            return;
        }

        var wallet = lockWallet(userId);
        wallet.setAvailableBalance(wallet.getAvailableBalance().add(normalizedAmount));
        walletRepository.save(wallet);

        writeLedger(
                wallet,
                WalletTransactionType.TASK_REWARD,
                bizNo,
                WalletLedgerDirection.IN,
                normalizedAmount,
                "任务收益入账"
        );
    }

    /**
     * 邀请返佣入账。返佣记录先做来源幂等，钱包流水再用业务号兜底防止重复到账。
     */
    @Transactional
    public void creditInviteCommission(Long userId, String bizNo, BigDecimal amount) {
        var normalizedAmount = normalizeAmount(amount);
        if (ledgerRepository.existsByBizTypeAndBizNo(WalletTransactionType.INVITE_COMMISSION.name(), bizNo)) {
            return;
        }

        var wallet = lockWallet(userId);
        wallet.setAvailableBalance(wallet.getAvailableBalance().add(normalizedAmount));
        walletRepository.save(wallet);

        writeLedger(
                wallet,
                WalletTransactionType.INVITE_COMMISSION,
                bizNo,
                WalletLedgerDirection.IN,
                normalizedAmount,
                "邀请返佣入账"
        );
    }

    /**
     * 签到奖励入账。签到记录和钱包流水使用同一业务号，防止同日奖励重复到账。
     */
    @Transactional
    public void creditCheckinReward(Long userId, String bizNo, BigDecimal amount) {
        var normalizedAmount = normalizeAmount(amount);
        if (ledgerRepository.existsByBizTypeAndBizNo(WalletTransactionType.CHECKIN_REWARD.name(), bizNo)) {
            return;
        }

        var wallet = lockWallet(userId);
        wallet.setAvailableBalance(wallet.getAvailableBalance().add(normalizedAmount));
        walletRepository.save(wallet);

        writeLedger(
                wallet,
                WalletTransactionType.CHECKIN_REWARD,
                bizNo,
                WalletLedgerDirection.IN,
                normalizedAmount,
                "签到奖励入账"
        );
    }

    /**
     * 分享任务奖励入账。审核记录和钱包流水使用同一业务号，避免后台重复审核导致重复发奖。
     */
    @Transactional
    public void creditShareTaskReward(Long userId, String bizNo, BigDecimal amount) {
        var normalizedAmount = normalizeAmount(amount);
        if (ledgerRepository.existsByBizTypeAndBizNo(WalletTransactionType.SHARE_TASK_REWARD.name(), bizNo)) {
            return;
        }

        var wallet = lockWallet(userId);
        wallet.setAvailableBalance(wallet.getAvailableBalance().add(normalizedAmount));
        walletRepository.save(wallet);

        writeLedger(
                wallet,
                WalletTransactionType.SHARE_TASK_REWARD,
                bizNo,
                WalletLedgerDirection.IN,
                normalizedAmount,
                "分享任务奖励入账"
        );
    }

    /**
     * 抽奖余额奖励入账。抽奖记录先落库并生成业务号，钱包流水再用业务号兜底防止重复发放。
     */
    @Transactional
    public void creditLotteryReward(Long userId, String bizNo, BigDecimal amount) {
        var normalizedAmount = normalizeAmount(amount);
        if (ledgerRepository.existsByBizTypeAndBizNo(WalletTransactionType.LOTTERY_REWARD.name(), bizNo)) {
            return;
        }

        var wallet = lockWallet(userId);
        wallet.setAvailableBalance(wallet.getAvailableBalance().add(normalizedAmount));
        walletRepository.save(wallet);

        writeLedger(
                wallet,
                WalletTransactionType.LOTTERY_REWARD,
                bizNo,
                WalletLedgerDirection.IN,
                normalizedAmount,
                "抽奖余额奖励入账"
        );
    }

    /**
     * 任务中心奖励入账。任务中心记录审核通过后才调用，业务号兜底防止重复审核导致重复发奖。
     */
    @Transactional
    public void creditTaskCenterReward(Long userId, String bizNo, BigDecimal amount) {
        var normalizedAmount = normalizeAmount(amount);
        if (ledgerRepository.existsByBizTypeAndBizNo(WalletTransactionType.TASK_CENTER_REWARD.name(), bizNo)) {
            return;
        }

        var wallet = lockWallet(userId);
        wallet.setAvailableBalance(wallet.getAvailableBalance().add(normalizedAmount));
        walletRepository.save(wallet);

        writeLedger(
                wallet,
                WalletTransactionType.TASK_CENTER_REWARD,
                bizNo,
                WalletLedgerDirection.IN,
                normalizedAmount,
                "任务中心奖励入账"
        );
    }

    /**
     * VIP 升级扣款。用户等级变更由 VIP 服务持有用户行锁完成，这里只负责钱包资金一致性。
     */
    @Transactional
    public void debitVipUpgrade(Long userId, String bizNo, BigDecimal amount) {
        var normalizedAmount = normalizeAmount(amount);
        if (ledgerRepository.existsByBizTypeAndBizNo(WalletTransactionType.VIP_UPGRADE.name(), bizNo)) {
            return;
        }

        var wallet = lockWallet(userId);
        if (wallet.getAvailableBalance().compareTo(normalizedAmount) < 0) {
            throw new BusinessException("INSUFFICIENT_BALANCE", "可用余额不足");
        }

        wallet.setAvailableBalance(wallet.getAvailableBalance().subtract(normalizedAmount));
        walletRepository.save(wallet);

        writeLedger(
                wallet,
                WalletTransactionType.VIP_UPGRADE,
                bizNo,
                WalletLedgerDirection.OUT,
                normalizedAmount,
                "VIP 升级扣款"
        );
    }

    /**
     * 站内转账。先按用户 ID 固定顺序锁定双方钱包，避免 A 转 B 与 B 转 A 并发时产生死锁。
     */
    @Transactional
    public void transferAvailableBalance(Long fromUserId, Long toUserId, String bizNo, BigDecimal amount) {
        if (fromUserId.equals(toUserId)) {
            throw new BusinessException("INVALID_TRANSFER_TARGET", "不能转账给自己");
        }
        var normalizedAmount = normalizeAmount(amount);
        var outExists = ledgerRepository.existsByBizTypeAndBizNo(WalletTransactionType.TRANSFER_OUT.name(), bizNo);
        var inExists = ledgerRepository.existsByBizTypeAndBizNo(WalletTransactionType.TRANSFER_IN.name(), bizNo);
        if (outExists && inExists) {
            return;
        }
        if (outExists || inExists) {
            throw new BusinessException("TRANSFER_LEDGER_INCONSISTENT", "转账流水状态异常");
        }

        var firstWallet = lockWallet(Math.min(fromUserId, toUserId));
        var secondWallet = lockWallet(Math.max(fromUserId, toUserId));
        var fromWallet = firstWallet.getUserId().equals(fromUserId) ? firstWallet : secondWallet;
        var toWallet = firstWallet.getUserId().equals(toUserId) ? firstWallet : secondWallet;
        if (fromWallet.getAvailableBalance().compareTo(normalizedAmount) < 0) {
            throw new BusinessException("INSUFFICIENT_BALANCE", "可用余额不足");
        }

        fromWallet.setAvailableBalance(fromWallet.getAvailableBalance().subtract(normalizedAmount));
        toWallet.setAvailableBalance(toWallet.getAvailableBalance().add(normalizedAmount));
        walletRepository.save(fromWallet);
        walletRepository.save(toWallet);

        writeLedger(
                fromWallet,
                WalletTransactionType.TRANSFER_OUT,
                bizNo,
                WalletLedgerDirection.OUT,
                normalizedAmount,
                "站内转账转出"
        );
        writeLedger(
                toWallet,
                WalletTransactionType.TRANSFER_IN,
                bizNo,
                WalletLedgerDirection.IN,
                normalizedAmount,
                "站内转账转入"
        );
    }

    /**
     * 校验用户是否允许提现。先锁用户行再进入钱包冻结，保证后台实名审核和用户提现申请不会并发错位。
     */
    private void ensureWithdrawAllowed(Long userId) {
        var user = userRepository.findLockedById(userId)
                .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "用户不存在"));
        if (user.getKycStatus() != KycStatus.VERIFIED) {
            throw new BusinessException("KYC_REQUIRED", "完成实名审核后才能提现");
        }
        if (!Boolean.TRUE.equals(user.getWithdrawEnabled())) {
            throw new BusinessException("WITHDRAW_DISABLED_BY_ADMIN", "该会员提现已被后台关闭");
        }
    }

    /**
     * 以行锁读取钱包，保证同一用户的并发资金操作串行执行。
     */
    private UserWallet lockWallet(Long userId) {
        return walletRepository.findWithLockByUserId(userId)
                .orElseThrow(() -> new BusinessException("WALLET_NOT_FOUND", "钱包不存在"));
    }

    /**
     * 以行锁读取充值订单，避免同一订单被多个后台操作同时审核。
     */
    private RechargeOrder lockRechargeOrder(Long orderId) {
        return rechargeOrderRepository.findLockedById(orderId)
                .orElseThrow(() -> new BusinessException("ORDER_NOT_FOUND", "充值订单不存在"));
    }

    /**
     * 以行锁读取提现订单，避免同一订单被多个后台操作同时审核。
     */
    private WithdrawOrder lockWithdrawOrder(Long orderId) {
        return withdrawOrderRepository.findLockedById(orderId)
                .orElseThrow(() -> new BusinessException("ORDER_NOT_FOUND", "提现订单不存在"));
    }

    /**
     * 限制订单只能从待审核状态进入最终状态，防止重复入账或重复解冻。
     */
    private void ensurePending(WalletOrderStatus status) {
        if (status != WalletOrderStatus.PENDING) {
            throw new BusinessException("ORDER_REVIEWED", "订单已审核");
        }
    }

    /**
     * 写入账变流水。账变用于审计资金变化来源，和余额更新保持同一事务。
     */
    private void writeLedger(
            UserWallet wallet,
            WalletTransactionType type,
            String bizNo,
            WalletLedgerDirection direction,
            BigDecimal amount,
            String remark
    ) {
        var ledger = new WalletLedger();
        ledger.setUserId(wallet.getUserId());
        ledger.setWalletId(wallet.getId());
        ledger.setBizType(type.name());
        ledger.setBizNo(bizNo);
        ledger.setDirection(direction);
        ledger.setAmount(amount);
        ledger.setBalanceAfter(wallet.getAvailableBalance());
        ledger.setRemark(remark);
        ledgerRepository.save(ledger);
    }

    /**
     * 统一校验并规整金额，避免零金额、负金额和无意义小数尾部进入账务链路。
     */
    private BigDecimal normalizeAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("INVALID_AMOUNT", "金额必须大于 0");
        }
        return amount.stripTrailingZeros();
    }

    /**
     * 生成业务订单号，前缀区分订单类型，随机段降低同毫秒冲突概率。
     */
    private String nextOrderNo(String prefix) {
        return prefix + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    /**
     * 将空白字符串统一转换为 null，减少数据库中空字符串和 null 混用。
     */
    private String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}