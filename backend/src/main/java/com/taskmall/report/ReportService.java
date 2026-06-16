package com.taskmall.report;

import com.taskmall.checkin.CheckinRecord;
import com.taskmall.checkin.CheckinRecordRepository;
import com.taskmall.commission.CommissionRecord;
import com.taskmall.commission.CommissionRecordRepository;
import com.taskmall.commission.CommissionRecordStatus;
import com.taskmall.lottery.LotteryRecordRepository;
import com.taskmall.lottery.LotteryPrizeType;
import com.taskmall.payment.PaymentOrderRepository;
import com.taskmall.payment.PaymentOrderStatus;
import com.taskmall.payment.PaymentOrderType;
import com.taskmall.payment.TransferOrderRepository;
import com.taskmall.sharetask.ShareTaskRecordRepository;
import com.taskmall.sharetask.ShareTaskRecordStatus;
import com.taskmall.task.MallTaskRepository;
import com.taskmall.task.TaskRecordRepository;
import com.taskmall.task.TaskRecordStatus;
import com.taskmall.task.TaskStatus;
import com.taskmall.user.User;
import com.taskmall.user.UserRepository;
import com.taskmall.user.UserStatus;
import com.taskmall.wallet.RechargeOrder;
import com.taskmall.wallet.RechargeOrderRepository;
import com.taskmall.wallet.UserWalletRepository;
import com.taskmall.wallet.WalletLedger;
import com.taskmall.wallet.WalletLedgerDirection;
import com.taskmall.wallet.WalletLedgerRepository;
import com.taskmall.wallet.WalletOrderStatus;
import com.taskmall.wallet.WalletTransactionType;
import com.taskmall.wallet.WithdrawOrder;
import com.taskmall.wallet.WithdrawOrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 后台报表服务，只做只读聚合，避免报表查询影响钱包、审核和任务结算事务。
 */
@Service
public class ReportService {

    private final UserRepository userRepository;
    private final UserWalletRepository walletRepository;
    private final RechargeOrderRepository rechargeOrderRepository;
    private final WithdrawOrderRepository withdrawOrderRepository;
    private final MallTaskRepository taskRepository;
    private final TaskRecordRepository taskRecordRepository;
    private final CommissionRecordRepository commissionRecordRepository;
    private final WalletLedgerRepository walletLedgerRepository;
    private final ShareTaskRecordRepository shareTaskRecordRepository;
    private final LotteryRecordRepository lotteryRecordRepository;
    private final CheckinRecordRepository checkinRecordRepository;
    private final TransferOrderRepository transferOrderRepository;
    private final PaymentOrderRepository paymentOrderRepository;

    /**
     * 注入各业务仓储，报表层只读取聚合数据，不直接修改任何业务状态。
     */
    public ReportService(
            UserRepository userRepository,
            UserWalletRepository walletRepository,
            RechargeOrderRepository rechargeOrderRepository,
            WithdrawOrderRepository withdrawOrderRepository,
            MallTaskRepository taskRepository,
            TaskRecordRepository taskRecordRepository,
            CommissionRecordRepository commissionRecordRepository,
            WalletLedgerRepository walletLedgerRepository,
            ShareTaskRecordRepository shareTaskRecordRepository,
            LotteryRecordRepository lotteryRecordRepository,
            CheckinRecordRepository checkinRecordRepository,
            TransferOrderRepository transferOrderRepository,
            PaymentOrderRepository paymentOrderRepository
    ) {
        this.userRepository = userRepository;
        this.walletRepository = walletRepository;
        this.rechargeOrderRepository = rechargeOrderRepository;
        this.withdrawOrderRepository = withdrawOrderRepository;
        this.taskRepository = taskRepository;
        this.taskRecordRepository = taskRecordRepository;
        this.commissionRecordRepository = commissionRecordRepository;
        this.walletLedgerRepository = walletLedgerRepository;
        this.shareTaskRecordRepository = shareTaskRecordRepository;
        this.lotteryRecordRepository = lotteryRecordRepository;
        this.checkinRecordRepository = checkinRecordRepository;
        this.transferOrderRepository = transferOrderRepository;
        this.paymentOrderRepository = paymentOrderRepository;
    }

    /**
     * 汇总后台基础运营指标。统计口径固定在服务端，确保控制台和报表页展示一致。
     */
    @Transactional(readOnly = true)
    public AdminReportOverview adminOverview() {
        return new AdminReportOverview(
                userRepository.count(),
                userRepository.countByStatus(UserStatus.ACTIVE),
                userRepository.countByStatus(UserStatus.DISABLED),
                walletRepository.sumAvailableBalance(),
                walletRepository.sumFrozenBalance(),
                rechargeOrderRepository.sumAmountByStatus(WalletOrderStatus.APPROVED),
                rechargeOrderRepository.countByStatus(WalletOrderStatus.PENDING),
                withdrawOrderRepository.sumAmountByStatus(WalletOrderStatus.APPROVED),
                withdrawOrderRepository.countByStatus(WalletOrderStatus.PENDING),
                taskRepository.countByStatus(TaskStatus.ENABLED),
                taskRepository.countByStatus(TaskStatus.DISABLED),
                taskRecordRepository.countByStatus(TaskRecordStatus.CLAIMED),
                taskRecordRepository.countByStatus(TaskRecordStatus.SUBMITTED),
                taskRecordRepository.countByStatus(TaskRecordStatus.APPROVED),
                taskRecordRepository.sumRewardByStatus(TaskRecordStatus.APPROVED),
                commissionRecordRepository.countByStatus(CommissionRecordStatus.SETTLED),
                commissionRecordRepository.sumAmountByStatus(CommissionRecordStatus.SETTLED)
        );
    }

    /**
     * 汇总团队和返佣排行。团队层级按 users.parentId 计算，返佣金额按已结算记录聚合。
     */
    @Transactional(readOnly = true)
    public List<AdminTeamCommissionReport> adminTeamCommissions() {
        var users = userRepository.findAllByOrderByIdDesc();
        var directMembersByParent = users.stream()
                .filter(user -> user.getParentId() != null)
                .collect(Collectors.groupingBy(User::getParentId));
        var settledCommissionsByUser = commissionRecordRepository.findByStatus(CommissionRecordStatus.SETTLED).stream()
                .collect(Collectors.groupingBy(CommissionRecord::getUserId));

        return users.stream()
                .map(user -> toTeamCommissionReport(user, directMembersByParent, settledCommissionsByUser))
                .filter(row -> row.directCount() > 0 || row.commissionCount() > 0)
                .sorted(Comparator.comparing(AdminTeamCommissionReport::commissionAmount).reversed()
                        .thenComparing(AdminTeamCommissionReport::directCount, Comparator.reverseOrder())
                        .thenComparing(AdminTeamCommissionReport::userId, Comparator.reverseOrder()))
                .toList();
    }

    /**
     * 构建后台团队层级树。树只读取 parentId 关系，不改变团队归属或返佣结算结果。
     */
    @Transactional(readOnly = true)
    public List<AdminTeamTreeNode> adminTeamTree() {
        var users = userRepository.findAllByOrderByIdDesc();
        var directMembersByParent = users.stream()
                .filter(user -> user.getParentId() != null)
                .collect(Collectors.groupingBy(User::getParentId));
        var settledCommissionsByUser = commissionRecordRepository.findByStatus(CommissionRecordStatus.SETTLED).stream()
                .collect(Collectors.groupingBy(CommissionRecord::getUserId));
        var userIds = users.stream().map(User::getId).collect(Collectors.toSet());
        return users.stream()
                .filter(user -> user.getParentId() == null || !userIds.contains(user.getParentId()))
                .sorted(Comparator.comparing(User::getId).reversed())
                .map(user -> toTeamTreeNode(user, directMembersByParent, settledCommissionsByUser, new HashSet<>()))
                .toList();
    }

    /**
     * 查询后台返佣明细。明细保留上级和来源下级账号，方便运营核对每一笔返佣来源。
     */
    @Transactional(readOnly = true)
    public List<AdminCommissionDetailReport> adminCommissionDetails() {
        var usersById = userRepository.findAllByOrderByIdDesc().stream()
                .collect(Collectors.toMap(User::getId, Function.identity()));
        return commissionRecordRepository.findAll().stream()
                .sorted(Comparator.comparing(CommissionRecord::getId).reversed())
                .map(record -> toCommissionDetailReport(record, usersById))
                .toList();
    }

    /**
     * 导出返佣明细 CSV。导出内容来自只读报表口径，避免导出过程触发任何资金或状态变化。
     */
    @Transactional(readOnly = true)
    public byte[] exportCommissionDetailsCsv() {
        var lines = new ArrayList<String>();
        lines.add("记录ID,上级ID,上级账号,来源用户ID,来源账号,来源业务号,收益基数,返佣比例,返佣金额,状态,创建时间");
        adminCommissionDetails().forEach(row -> lines.add(String.join(",",
                csv(row.id()),
                csv(row.userId()),
                csv(row.account()),
                csv(row.sourceUserId()),
                csv(row.sourceAccount()),
                csv(row.sourceBizNo()),
                csv(row.baseAmount()),
                csv(row.rate()),
                csv(row.amount()),
                csv(row.status()),
                csv(row.createdAt())
        )));
        return String.join("\n", lines).getBytes(StandardCharsets.UTF_8);
    }

    /**
     * 查询财务日报。日报按自然日聚合真实充值、提现、账变和奖励成本，不读取运营假数据。
     */
    @Transactional(readOnly = true)
    public List<AdminFinancialDailyReport> adminFinancialDailyReports() {
        var users = userRepository.findAllByOrderByIdDesc();
        var recharges = rechargeOrderRepository.findAll();
        var withdraws = withdrawOrderRepository.findAll();
        var ledgers = walletLedgerRepository.findAll();
        var reportDates = new LinkedHashSet<LocalDate>();
        users.forEach(user -> reportDates.add(toLocalDate(user.getCreatedAt())));
        recharges.forEach(order -> reportDates.add(toLocalDate(order.getReviewedAt() == null ? order.getCreatedAt() : order.getReviewedAt())));
        withdraws.forEach(order -> reportDates.add(toLocalDate(order.getReviewedAt() == null ? order.getCreatedAt() : order.getReviewedAt())));
        ledgers.forEach(ledger -> reportDates.add(toLocalDate(ledger.getCreatedAt())));
        return reportDates.stream()
                .sorted(Comparator.reverseOrder())
                .map(day -> toFinancialDailyReport(day, users, recharges, withdraws, ledgers))
                .toList();
    }

    /**
     * 查询代理列表报表。代理口径来自当前邀请关系和真实业务数据，不触发任何返佣重算。
     */
    @Transactional(readOnly = true)
    public List<AdminAgentReport> adminAgentReports() {
        var users = userRepository.findAllByOrderByIdDesc();
        var directMembersByParent = users.stream()
                .filter(user -> user.getParentId() != null)
                .collect(Collectors.groupingBy(User::getParentId));
        var rechargeAmountByUser = rechargeOrderRepository.findAll().stream()
                .filter(order -> order.getStatus() == WalletOrderStatus.APPROVED)
                .collect(Collectors.groupingBy(RechargeOrder::getUserId,
                        Collectors.mapping(RechargeOrder::getAmount, Collectors.reducing(BigDecimal.ZERO, BigDecimal::add))));
        var taskRewardByUser = walletLedgerRepository.findAll().stream()
                .filter(ledger -> ledger.getDirection() == WalletLedgerDirection.IN)
                .filter(ledger -> ledger.getBizType().equals(WalletTransactionType.TASK_REWARD.name())
                        || ledger.getBizType().equals(WalletTransactionType.TASK_CENTER_REWARD.name()))
                .collect(Collectors.groupingBy(WalletLedger::getUserId,
                        Collectors.mapping(WalletLedger::getAmount, Collectors.reducing(BigDecimal.ZERO, BigDecimal::add))));
        var settledCommissionsByUser = commissionRecordRepository.findByStatus(CommissionRecordStatus.SETTLED).stream()
                .collect(Collectors.groupingBy(CommissionRecord::getUserId));

        return users.stream()
                .map(user -> toAgentReport(user, directMembersByParent, rechargeAmountByUser, taskRewardByUser, settledCommissionsByUser))
                .sorted(Comparator.comparing(AdminAgentReport::teamRechargeAmount).reversed()
                        .thenComparing(AdminAgentReport::commissionAmount, Comparator.reverseOrder())
                        .thenComparing(AdminAgentReport::directCount, Comparator.reverseOrder())
                        .thenComparing(AdminAgentReport::userId, Comparator.reverseOrder()))
                .toList();
    }

    /**
     * 查询充值返利排行。排行只做统计展示，不生成新的返利记录或钱包流水。
     */
    @Transactional(readOnly = true)
    public List<AdminRechargeRebateRankingReport> adminRechargeRebateRankings() {
        var rankNo = new int[]{1};
        return adminAgentReports().stream()
                .filter(row -> row.ownRechargeAmount().compareTo(BigDecimal.ZERO) > 0
                        || row.teamRechargeAmount().compareTo(BigDecimal.ZERO) > 0
                        || row.commissionAmount().compareTo(BigDecimal.ZERO) > 0)
                .sorted(Comparator.comparing(AdminAgentReport::teamRechargeAmount).reversed()
                        .thenComparing(AdminAgentReport::ownRechargeAmount, Comparator.reverseOrder())
                        .thenComparing(AdminAgentReport::commissionAmount, Comparator.reverseOrder())
                        .thenComparing(AdminAgentReport::userId, Comparator.reverseOrder()))
                .map(row -> new AdminRechargeRebateRankingReport(
                        rankNo[0]++,
                        row.userId(),
                        row.account(),
                        row.vipLevel(),
                        row.directCount(),
                        row.totalTeamCount(),
                        row.ownRechargeAmount(),
                        row.teamRechargeAmount(),
                        row.commissionAmount()
                ))
                .toList();
    }

    /**
     * 查询综合统计报表。统计项覆盖会员、财务、任务、活动、安全支付边界等后台验收口径。
     */
    @Transactional(readOnly = true)
    public List<AdminStatisticsReport> adminStatisticsReports() {
        var statistics = new ArrayList<AdminStatisticsReport>();
        var shareRecords = shareTaskRecordRepository.findAll();
        var lotteryRecords = lotteryRecordRepository.findAll();
        var checkinRecords = checkinRecordRepository.findAll();
        var transfers = transferOrderRepository.findAll();
        var paymentOrders = paymentOrderRepository.findAll();
        var ledgers = walletLedgerRepository.findAll();

        statistics.add(new AdminStatisticsReport("会员", "会员总数", userRepository.count(), BigDecimal.ZERO, "平台注册会员数量，包含正常和禁用账号。"));
        statistics.add(new AdminStatisticsReport("会员", "正常会员", userRepository.countByStatus(UserStatus.ACTIVE), BigDecimal.ZERO, "当前可登录并参与业务的会员数量。"));
        statistics.add(new AdminStatisticsReport("会员", "禁用会员", userRepository.countByStatus(UserStatus.DISABLED), BigDecimal.ZERO, "后台已禁用的会员数量。"));
        statistics.add(new AdminStatisticsReport("财务", "审核通过充值", rechargeOrderRepository.countByStatus(WalletOrderStatus.APPROVED), rechargeOrderRepository.sumAmountByStatus(WalletOrderStatus.APPROVED), "已确认入账的充值订单。"));
        statistics.add(new AdminStatisticsReport("财务", "待审充值", rechargeOrderRepository.countByStatus(WalletOrderStatus.PENDING), BigDecimal.ZERO, "等待后台处理的充值订单。"));
        statistics.add(new AdminStatisticsReport("财务", "审核通过提现", withdrawOrderRepository.countByStatus(WalletOrderStatus.APPROVED), withdrawOrderRepository.sumAmountByStatus(WalletOrderStatus.APPROVED), "已确认出款的提现订单。"));
        statistics.add(new AdminStatisticsReport("财务", "待审提现", withdrawOrderRepository.countByStatus(WalletOrderStatus.PENDING), BigDecimal.ZERO, "等待后台处理且仍占用冻结余额的提现订单。"));
        statistics.add(new AdminStatisticsReport("钱包", "可用余额合计", 0L, walletRepository.sumAvailableBalance(), "全部用户钱包当前可用余额合计。"));
        statistics.add(new AdminStatisticsReport("钱包", "冻结余额合计", 0L, walletRepository.sumFrozenBalance(), "全部用户钱包当前冻结余额合计。"));
        statistics.add(new AdminStatisticsReport("钱包", "收入流水", countLedgersByDirection(ledgers, WalletLedgerDirection.IN), sumLedgersByDirection(ledgers, WalletLedgerDirection.IN), "所有真实入账方向钱包流水。"));
        statistics.add(new AdminStatisticsReport("钱包", "支出流水", countLedgersByDirection(ledgers, WalletLedgerDirection.OUT), sumLedgersByDirection(ledgers, WalletLedgerDirection.OUT), "所有真实扣款方向钱包流水。"));
        statistics.add(new AdminStatisticsReport("任务", "已结算普通任务", taskRecordRepository.countByStatus(TaskRecordStatus.APPROVED), taskRecordRepository.sumRewardByStatus(TaskRecordStatus.APPROVED), "普通任务审核通过并已发放奖励的记录。"));
        statistics.add(new AdminStatisticsReport("分享任务", "已通过分享任务", countShareRecordsByStatus(shareRecords, ShareTaskRecordStatus.APPROVED), sumApprovedShareRewards(shareRecords), "分享任务审核通过并已发放奖励的记录。"));
        statistics.add(new AdminStatisticsReport("抽奖", "余额类中奖", countBalanceLotteryRecords(lotteryRecords), sumBalanceLotteryRewards(lotteryRecords), "中奖后真实进入钱包的余额类奖品。"));
        statistics.add(new AdminStatisticsReport("签到", "签到奖励", (long) checkinRecords.size(), sumCheckinRewards(checkinRecords), "已生成签到记录并入账的奖励。"));
        statistics.add(new AdminStatisticsReport("邀请", "已结算返佣", commissionRecordRepository.countByStatus(CommissionRecordStatus.SETTLED), commissionRecordRepository.sumAmountByStatus(CommissionRecordStatus.SETTLED), "下级收益触发并已入账的邀请返佣。"));
        statistics.add(new AdminStatisticsReport("站内转账", "已完成转账", (long) transfers.size(), sum(transfers.stream().map(com.taskmall.payment.TransferOrder::getAmount).toList()), "站内转账真实扣减转出方并增加接收方余额。"));
        statistics.add(new AdminStatisticsReport("支付订单", "充值适配订单", countPaymentOrdersByType(paymentOrders, PaymentOrderType.RECHARGE), sumPaymentOrdersByType(paymentOrders, PaymentOrderType.RECHARGE), "仅用于外部支付适配审计，不直接改变钱包余额。"));
        statistics.add(new AdminStatisticsReport("支付订单", "提现适配订单", countPaymentOrdersByType(paymentOrders, PaymentOrderType.WITHDRAW), sumPaymentOrdersByType(paymentOrders, PaymentOrderType.WITHDRAW), "仅用于外部出款适配审计，不直接改变钱包余额。"));
        statistics.add(new AdminStatisticsReport("支付订单", "已完成适配订单", countPaymentOrdersByStatus(paymentOrders, PaymentOrderStatus.COMPLETED), BigDecimal.ZERO, "支付订单框架内已标记完成的审计订单。"));
        return statistics;
    }

    /**
     * 导出财务日报 CSV。导出内容使用后端日报口径，避免前端自行重算资金指标。
     */
    @Transactional(readOnly = true)
    public byte[] exportFinancialDailyReportsCsv() {
        var lines = new ArrayList<String>();
        lines.add("日期,新增会员,通过充值笔数,通过充值金额,待审充值笔数,通过提现笔数,通过提现金额,待审提现笔数,任务奖励,邀请返佣,运营奖励,转入金额,转出金额,钱包收入,钱包支出,冻结金额,解冻金额,充提净额");
        adminFinancialDailyReports().forEach(row -> lines.add(String.join(",",
                csv(row.reportDate()),
                csv(row.registeredMembers()),
                csv(row.approvedRechargeCount()),
                csv(row.approvedRechargeAmount()),
                csv(row.pendingRechargeCount()),
                csv(row.approvedWithdrawCount()),
                csv(row.approvedWithdrawAmount()),
                csv(row.pendingWithdrawCount()),
                csv(row.taskRewardAmount()),
                csv(row.commissionAmount()),
                csv(row.operationRewardAmount()),
                csv(row.transferInAmount()),
                csv(row.transferOutAmount()),
                csv(row.walletIncomeAmount()),
                csv(row.walletOutcomeAmount()),
                csv(row.freezeAmount()),
                csv(row.unfreezeAmount()),
                csv(row.netRechargeWithdrawAmount())
        )));
        return String.join("\n", lines).getBytes(StandardCharsets.UTF_8);
    }

    /**
     * 导出代理列表 CSV。导出只读取当前邀请关系和真实金额聚合，不改变团队或返佣状态。
     */
    @Transactional(readOnly = true)
    public byte[] exportAgentReportsCsv() {
        var lines = new ArrayList<String>();
        lines.add("会员ID,账号,VIP,状态,上级ID,直属人数,二级人数,团队总人数,自充金额,直属充值,团队充值,直属任务收益,团队任务收益,返佣笔数,返佣金额,注册时间");
        adminAgentReports().forEach(row -> lines.add(String.join(",",
                csv(row.userId()),
                csv(row.account()),
                csv(row.vipLevel()),
                csv(row.status()),
                csv(row.parentId()),
                csv(row.directCount()),
                csv(row.secondLevelCount()),
                csv(row.totalTeamCount()),
                csv(row.ownRechargeAmount()),
                csv(row.directRechargeAmount()),
                csv(row.teamRechargeAmount()),
                csv(row.directTaskRewardAmount()),
                csv(row.teamTaskRewardAmount()),
                csv(row.commissionCount()),
                csv(row.commissionAmount()),
                csv(row.joinedAt())
        )));
        return String.join("\n", lines).getBytes(StandardCharsets.UTF_8);
    }

    /**
     * 导出充值返利排行 CSV。导出只读排行结果，不创建任何返利订单。
     */
    @Transactional(readOnly = true)
    public byte[] exportRechargeRebateRankingsCsv() {
        var lines = new ArrayList<String>();
        lines.add("排名,会员ID,账号,VIP,直属人数,团队总人数,自充金额,团队充值,返佣金额");
        adminRechargeRebateRankings().forEach(row -> lines.add(String.join(",",
                csv(row.rankNo()),
                csv(row.userId()),
                csv(row.account()),
                csv(row.vipLevel()),
                csv(row.directCount()),
                csv(row.totalTeamCount()),
                csv(row.ownRechargeAmount()),
                csv(row.teamRechargeAmount()),
                csv(row.commissionAmount())
        )));
        return String.join("\n", lines).getBytes(StandardCharsets.UTF_8);
    }

    /**
     * 导出综合统计 CSV。导出沿用后台统计项，避免运营下载结果和页面展示不一致。
     */
    @Transactional(readOnly = true)
    public byte[] exportStatisticsReportsCsv() {
        var lines = new ArrayList<String>();
        lines.add("模块,指标,数量,金额,说明");
        adminStatisticsReports().forEach(row -> lines.add(String.join(",",
                csv(row.module()),
                csv(row.metric()),
                csv(row.countValue()),
                csv(row.amountValue()),
                csv(row.description())
        )));
        return String.join("\n", lines).getBytes(StandardCharsets.UTF_8);
    }

    /**
     * 将单个会员转换为团队返佣统计行，直属和二级团队均以当前 parentId 关系实时计算。
     */
    private AdminTeamCommissionReport toTeamCommissionReport(
            User user,
            java.util.Map<Long, List<User>> directMembersByParent,
            java.util.Map<Long, List<CommissionRecord>> settledCommissionsByUser
    ) {
        var directMembers = directMembersByParent.getOrDefault(user.getId(), Collections.emptyList());
        var secondLevelCount = directMembers.stream()
                .map(User::getId)
                .mapToInt(childId -> directMembersByParent.getOrDefault(childId, Collections.emptyList()).size())
                .sum();
        var commissions = settledCommissionsByUser.getOrDefault(user.getId(), Collections.emptyList());
        var commissionAmount = sum(commissions.stream().map(CommissionRecord::getAmount).toList());
        var commissionBaseAmount = sum(commissions.stream().map(CommissionRecord::getBaseAmount).toList());
        return new AdminTeamCommissionReport(
                user.getId(),
                user.getAccount(),
                user.getVipLevel(),
                user.getStatus().name(),
                user.getParentId(),
                directMembers.size(),
                secondLevelCount,
                commissions.size(),
                commissionAmount,
                commissionBaseAmount,
                user.getCreatedAt()
        );
    }

    /**
     * 将会员转换为团队树节点。visited 用来防止异常环形 parentId 造成递归循环。
     */
    private AdminTeamTreeNode toTeamTreeNode(
            User user,
            java.util.Map<Long, List<User>> directMembersByParent,
            java.util.Map<Long, List<CommissionRecord>> settledCommissionsByUser,
            java.util.Set<Long> visited
    ) {
        if (!visited.add(user.getId())) {
            return new AdminTeamTreeNode(
                    user.getId(),
                    user.getAccount(),
                    user.getVipLevel(),
                    user.getStatus().name(),
                    user.getParentId(),
                    0,
                    0,
                    0,
                    BigDecimal.ZERO,
                    BigDecimal.ZERO,
                    user.getCreatedAt(),
                    List.of()
            );
        }
        var children = directMembersByParent.getOrDefault(user.getId(), Collections.emptyList()).stream()
                .sorted(Comparator.comparing(User::getId).reversed())
                .map(child -> toTeamTreeNode(child, directMembersByParent, settledCommissionsByUser, new HashSet<>(visited)))
                .toList();
        var commissions = settledCommissionsByUser.getOrDefault(user.getId(), Collections.emptyList());
        var commissionAmount = sum(commissions.stream().map(CommissionRecord::getAmount).toList());
        var commissionBaseAmount = sum(commissions.stream().map(CommissionRecord::getBaseAmount).toList());
        var totalTeamCount = children.stream().mapToInt(child -> 1 + child.totalTeamCount()).sum();
        return new AdminTeamTreeNode(
                user.getId(),
                user.getAccount(),
                user.getVipLevel(),
                user.getStatus().name(),
                user.getParentId(),
                children.size(),
                totalTeamCount,
                commissions.size(),
                commissionAmount,
                commissionBaseAmount,
                user.getCreatedAt(),
                children
        );
    }

    /**
     * 将返佣记录转换为后台明细行，账号缺失时保留 ID，避免历史异常数据导致报表中断。
     */
    private AdminCommissionDetailReport toCommissionDetailReport(
            CommissionRecord record,
            java.util.Map<Long, User> usersById
    ) {
        var user = usersById.get(record.getUserId());
        var sourceUser = usersById.get(record.getSourceUserId());
        return new AdminCommissionDetailReport(
                record.getId(),
                record.getUserId(),
                user == null ? "-" : user.getAccount(),
                record.getSourceUserId(),
                sourceUser == null ? "-" : sourceUser.getAccount(),
                record.getSourceBizNo(),
                record.getBaseAmount(),
                record.getRate(),
                record.getAmount(),
                record.getStatus().name(),
                record.getCreatedAt()
        );
    }

    /**
     * 按单日聚合财务数据。充值提现按审核完成时间归属，待审订单按创建时间归属。
     */
    private AdminFinancialDailyReport toFinancialDailyReport(
            LocalDate day,
            List<User> users,
            List<RechargeOrder> recharges,
            List<WithdrawOrder> withdraws,
            List<WalletLedger> ledgers
    ) {
        var dayRecharges = recharges.stream()
                .filter(order -> isSameDay(order.getReviewedAt() == null ? order.getCreatedAt() : order.getReviewedAt(), day))
                .toList();
        var dayWithdraws = withdraws.stream()
                .filter(order -> isSameDay(order.getReviewedAt() == null ? order.getCreatedAt() : order.getReviewedAt(), day))
                .toList();
        var dayLedgers = ledgers.stream()
                .filter(ledger -> isSameDay(ledger.getCreatedAt(), day))
                .toList();
        var approvedRechargeAmount = sum(dayRecharges.stream()
                .filter(order -> order.getStatus() == WalletOrderStatus.APPROVED)
                .map(RechargeOrder::getAmount)
                .toList());
        var approvedWithdrawAmount = sum(dayWithdraws.stream()
                .filter(order -> order.getStatus() == WalletOrderStatus.APPROVED)
                .map(WithdrawOrder::getAmount)
                .toList());
        return new AdminFinancialDailyReport(
                day,
                users.stream().filter(user -> isSameDay(user.getCreatedAt(), day)).count(),
                dayRecharges.stream().filter(order -> order.getStatus() == WalletOrderStatus.APPROVED).count(),
                approvedRechargeAmount,
                recharges.stream().filter(order -> order.getStatus() == WalletOrderStatus.PENDING && isSameDay(order.getCreatedAt(), day)).count(),
                dayWithdraws.stream().filter(order -> order.getStatus() == WalletOrderStatus.APPROVED).count(),
                approvedWithdrawAmount,
                withdraws.stream().filter(order -> order.getStatus() == WalletOrderStatus.PENDING && isSameDay(order.getCreatedAt(), day)).count(),
                sumLedgersByBizTypes(dayLedgers, WalletTransactionType.TASK_REWARD, WalletTransactionType.TASK_CENTER_REWARD),
                sumLedgersByBizTypes(dayLedgers, WalletTransactionType.INVITE_COMMISSION),
                sumLedgersByBizTypes(dayLedgers, WalletTransactionType.CHECKIN_REWARD, WalletTransactionType.SHARE_TASK_REWARD, WalletTransactionType.LOTTERY_REWARD),
                sumLedgersByBizTypes(dayLedgers, WalletTransactionType.TRANSFER_IN),
                sumLedgersByBizTypes(dayLedgers, WalletTransactionType.TRANSFER_OUT),
                sumLedgersByDirection(dayLedgers, WalletLedgerDirection.IN),
                sumLedgersByDirection(dayLedgers, WalletLedgerDirection.OUT),
                sumLedgersByDirection(dayLedgers, WalletLedgerDirection.FREEZE),
                sumLedgersByDirection(dayLedgers, WalletLedgerDirection.UNFREEZE),
                approvedRechargeAmount.subtract(approvedWithdrawAmount)
        );
    }

    /**
     * 将单个会员转换为代理报表行。团队范围以当前邀请树为准，异常循环会被 visited 集合截断。
     */
    private AdminAgentReport toAgentReport(
            User user,
            java.util.Map<Long, List<User>> directMembersByParent,
            java.util.Map<Long, BigDecimal> rechargeAmountByUser,
            java.util.Map<Long, BigDecimal> taskRewardByUser,
            java.util.Map<Long, List<CommissionRecord>> settledCommissionsByUser
    ) {
        var directMembers = directMembersByParent.getOrDefault(user.getId(), Collections.emptyList());
        var directIds = directMembers.stream().map(User::getId).toList();
        var descendantIds = descendantIds(user.getId(), directMembersByParent);
        var secondLevelCount = directMembers.stream()
                .map(User::getId)
                .mapToInt(childId -> directMembersByParent.getOrDefault(childId, Collections.emptyList()).size())
                .sum();
        var commissions = settledCommissionsByUser.getOrDefault(user.getId(), Collections.emptyList());
        return new AdminAgentReport(
                user.getId(),
                user.getAccount(),
                user.getVipLevel(),
                user.getStatus().name(),
                user.getParentId(),
                directMembers.size(),
                secondLevelCount,
                descendantIds.size(),
                rechargeAmountByUser.getOrDefault(user.getId(), BigDecimal.ZERO),
                sumAmountsByUserIds(directIds, rechargeAmountByUser),
                sumAmountsByUserIds(descendantIds, rechargeAmountByUser),
                sumAmountsByUserIds(directIds, taskRewardByUser),
                sumAmountsByUserIds(descendantIds, taskRewardByUser),
                commissions.size(),
                sum(commissions.stream().map(CommissionRecord::getAmount).toList()),
                user.getCreatedAt()
        );
    }

    /**
     * 获取某会员的全部下级 ID。使用队列展开树，避免深层团队递归过深影响报表查询稳定性。
     */
    private List<Long> descendantIds(Long rootUserId, java.util.Map<Long, List<User>> directMembersByParent) {
        var result = new ArrayList<Long>();
        var visited = new HashSet<Long>();
        var queue = new ArrayDeque<Long>();
        queue.add(rootUserId);
        visited.add(rootUserId);
        while (!queue.isEmpty()) {
            var parentId = queue.removeFirst();
            for (var child : directMembersByParent.getOrDefault(parentId, Collections.emptyList())) {
                if (visited.add(child.getId())) {
                    result.add(child.getId());
                    queue.add(child.getId());
                }
            }
        }
        return result;
    }

    /**
     * 按用户 ID 集合汇总金额映射，缺失用户按零处理，避免部分用户无充值或无收益导致空值。
     */
    private BigDecimal sumAmountsByUserIds(List<Long> userIds, java.util.Map<Long, BigDecimal> amountsByUser) {
        return userIds.stream()
                .map(userId -> amountsByUser.getOrDefault(userId, BigDecimal.ZERO))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 按账变方向统计流水数量，数量和金额拆分展示，避免运营把笔数当成金额。
     */
    private long countLedgersByDirection(List<WalletLedger> ledgers, WalletLedgerDirection direction) {
        return ledgers.stream().filter(ledger -> ledger.getDirection() == direction).count();
    }

    /**
     * 按账变方向汇总金额，资金日报和综合统计复用同一方向口径。
     */
    private BigDecimal sumLedgersByDirection(List<WalletLedger> ledgers, WalletLedgerDirection direction) {
        return sum(ledgers.stream()
                .filter(ledger -> ledger.getDirection() == direction)
                .map(WalletLedger::getAmount)
                .toList());
    }

    /**
     * 按钱包业务类型汇总金额，运营奖励、任务奖励和转账金额都通过真实钱包流水识别。
     */
    private BigDecimal sumLedgersByBizTypes(List<WalletLedger> ledgers, WalletTransactionType... types) {
        var typeNames = List.of(types).stream().map(Enum::name).collect(Collectors.toSet());
        return sum(ledgers.stream()
                .filter(ledger -> typeNames.contains(ledger.getBizType()))
                .map(WalletLedger::getAmount)
                .toList());
    }

    /**
     * 按分享任务状态统计记录数量，只有审核通过记录才会进入真实奖励成本。
     */
    private long countShareRecordsByStatus(List<com.taskmall.sharetask.ShareTaskRecord> records, ShareTaskRecordStatus status) {
        return records.stream().filter(record -> record.getStatus() == status).count();
    }

    /**
     * 汇总审核通过的分享任务奖励，驳回或未审核记录不计入成本。
     */
    private BigDecimal sumApprovedShareRewards(List<com.taskmall.sharetask.ShareTaskRecord> records) {
        return sum(records.stream()
                .filter(record -> record.getStatus() == ShareTaskRecordStatus.APPROVED)
                .map(com.taskmall.sharetask.ShareTaskRecord::getReward)
                .toList());
    }

    /**
     * 统计余额类抽奖中奖数量，非资金奖品和未中奖只作为活动记录展示。
     */
    private long countBalanceLotteryRecords(List<com.taskmall.lottery.LotteryRecord> records) {
        return records.stream().filter(record -> record.getPrizeType() == LotteryPrizeType.BALANCE).count();
    }

    /**
     * 汇总余额类抽奖金额，确保实物、虚拟奖和谢谢参与不进入资金统计。
     */
    private BigDecimal sumBalanceLotteryRewards(List<com.taskmall.lottery.LotteryRecord> records) {
        return sum(records.stream()
                .filter(record -> record.getPrizeType() == LotteryPrizeType.BALANCE)
                .map(com.taskmall.lottery.LotteryRecord::getAmount)
                .toList());
    }

    /**
     * 汇总签到奖励金额，签到记录和钱包流水使用相同业务号，报表只读取记录快照。
     */
    private BigDecimal sumCheckinRewards(List<CheckinRecord> records) {
        return sum(records.stream().map(CheckinRecord::getRewardAmount).toList());
    }

    /**
     * 按支付订单类型统计数量，支付订单只代表外部适配边界，不代表钱包已变动。
     */
    private long countPaymentOrdersByType(List<com.taskmall.payment.PaymentOrder> orders, PaymentOrderType type) {
        return orders.stream().filter(order -> order.getOrderType() == type).count();
    }

    /**
     * 按支付订单类型汇总金额，用于观察外部充值或提现自动化适配规模。
     */
    private BigDecimal sumPaymentOrdersByType(List<com.taskmall.payment.PaymentOrder> orders, PaymentOrderType type) {
        return sum(orders.stream()
                .filter(order -> order.getOrderType() == type)
                .map(com.taskmall.payment.PaymentOrder::getAmount)
                .toList());
    }

    /**
     * 按支付订单状态统计数量，状态只用于适配器审计，不参与钱包余额判断。
     */
    private long countPaymentOrdersByStatus(List<com.taskmall.payment.PaymentOrder> orders, PaymentOrderStatus status) {
        return orders.stream().filter(order -> order.getStatus() == status).count();
    }

    /**
     * 把时间转换为系统默认时区的自然日，日报按本机部署时区展示运营日期。
     */
    private LocalDate toLocalDate(java.time.Instant instant) {
        return instant.atZone(ZoneId.systemDefault()).toLocalDate();
    }

    /**
     * 判断时间是否归属指定自然日，空时间不归入任何日报日期。
     */
    private boolean isSameDay(java.time.Instant instant, LocalDate day) {
        return instant != null && toLocalDate(instant).equals(day);
    }

    /**
     * 转义 CSV 单元格，避免账号、业务号或时间字段中的逗号破坏导出列结构。
     */
    private String csv(Object value) {
        if (value == null) {
            return "";
        }
        var text = value.toString().replace("\"", "\"\"");
        return "\"" + text + "\"";
    }

    /**
     * 汇总金额列表，空列表按零金额返回，避免报表层出现空值判断分支。
     */
    private BigDecimal sum(List<BigDecimal> amounts) {
        return amounts.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}