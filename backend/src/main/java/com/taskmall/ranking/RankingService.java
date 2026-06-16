package com.taskmall.ranking;

import com.taskmall.common.BusinessException;
import com.taskmall.ranking.dto.OperationRankingEntryResponse;
import com.taskmall.ranking.dto.RankingItemResponse;
import com.taskmall.ranking.dto.RankingOverviewResponse;
import com.taskmall.ranking.dto.SaveOperationRankingEntryRequest;
import com.taskmall.task.TaskRecordRepository;
import com.taskmall.wallet.RechargeOrderRepository;
import com.taskmall.wallet.WalletLedgerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 排行榜业务服务，负责真实只读榜单和运营展示数据的分层聚合。
 */
@Service
public class RankingService {

    private static final int DEFAULT_LIMIT = 20;
    private static final int HOME_FEED_LIMIT = 30;

    private final WalletLedgerRepository walletLedgerRepository;
    private final RechargeOrderRepository rechargeOrderRepository;
    private final TaskRecordRepository taskRecordRepository;
    private final OperationRankingEntryRepository operationEntryRepository;

    /**
     * 注入真实业务聚合仓储和运营展示仓储，服务层统一控制真实数据与展示数据的隔离边界。
     */
    public RankingService(
            WalletLedgerRepository walletLedgerRepository,
            RechargeOrderRepository rechargeOrderRepository,
            TaskRecordRepository taskRecordRepository,
            OperationRankingEntryRepository operationEntryRepository
    ) {
        this.walletLedgerRepository = walletLedgerRepository;
        this.rechargeOrderRepository = rechargeOrderRepository;
        this.taskRecordRepository = taskRecordRepository;
        this.operationEntryRepository = operationEntryRepository;
    }

    /**
     * 查询前台排行榜总览。真实数据来自业务聚合，运营数据来自独立表，两者只在展示层混排。
     */
    @Transactional(readOnly = true)
    public RankingOverviewResponse overview() {
        return new RankingOverviewResponse(
                ranking(RankingType.EARNING, DEFAULT_LIMIT),
                ranking(RankingType.RECHARGE, DEFAULT_LIMIT),
                ranking(RankingType.TASK_REWARD, DEFAULT_LIMIT),
                ranking(RankingType.HOME_EARNING_FEED, HOME_FEED_LIMIT)
        );
    }

    /**
     * 查询单个榜单类型。首页滚动名单只读运营展示数据，避免把假数据误映射成真实用户收益。
     */
    @Transactional(readOnly = true)
    public List<RankingItemResponse> ranking(RankingType rankingType, int limit) {
        if (rankingType == RankingType.HOME_EARNING_FEED) {
            return operationItems(rankingType).stream()
                    .limit(normalizedLimit(limit))
                    .toList();
        }

        var items = new ArrayList<RankingItemResponse>();
        items.addAll(realItems(rankingType));
        items.addAll(operationItems(rankingType));
        return withRank(items.stream()
                .sorted(Comparator.comparing(RankingItemResponse::amount).reversed()
                        .thenComparing(item -> item.source() == RankingSource.OPERATION ? 1 : 0)
                        .thenComparing(RankingItemResponse::displayName))
                .limit(normalizedLimit(limit))
                .toList());
    }

    /**
     * 后台查询全部运营展示数据。后台只维护独立展示表，不允许修改真实排行榜聚合结果。
     */
    @Transactional(readOnly = true)
    public List<OperationRankingEntryResponse> adminEntries() {
        return operationEntryRepository.findAllByOrderByRankingTypeAscSortOrderAscIdDesc().stream()
                .map(this::toOperationEntryResponse)
                .toList();
    }

    /**
     * 后台新增运营展示数据。该数据只进入 operation_ranking_entries，不进入钱包、充值或任务表。
     */
    @Transactional
    public OperationRankingEntryResponse createEntry(SaveOperationRankingEntryRequest request) {
        var entry = new OperationRankingEntry();
        fillEntry(entry, request);
        return toOperationEntryResponse(operationEntryRepository.save(entry));
    }

    /**
     * 后台更新运营展示数据。更新只改变展示内容、排序和启停，不会反向影响真实财务统计。
     */
    @Transactional
    public OperationRankingEntryResponse updateEntry(Long entryId, SaveOperationRankingEntryRequest request) {
        var entry = operationEntryRepository.findById(entryId)
                .orElseThrow(() -> new BusinessException("RANKING_ENTRY_NOT_FOUND", "运营榜单数据不存在"));
        fillEntry(entry, request);
        return toOperationEntryResponse(operationEntryRepository.save(entry));
    }

    /**
     * 后台删除运营展示数据。删除只移除展示记录，不触碰真实资金、任务和充值数据。
     */
    @Transactional
    public void deleteEntry(Long entryId) {
        if (!operationEntryRepository.existsById(entryId)) {
            throw new BusinessException("RANKING_ENTRY_NOT_FOUND", "运营榜单数据不存在");
        }
        operationEntryRepository.deleteById(entryId);
    }

    /**
     * 按榜单类型读取真实聚合行，真实榜单只从已有业务表只读统计，不创建任何资金流水。
     */
    private List<RankingItemResponse> realItems(RankingType rankingType) {
        return switch (rankingType) {
            case EARNING -> toRealItems(RankingType.EARNING, walletLedgerRepository.aggregateIncomeRanking());
            case RECHARGE -> toRealItems(RankingType.RECHARGE, rechargeOrderRepository.aggregateApprovedRechargeRanking());
            case TASK_REWARD -> toRealItems(RankingType.TASK_REWARD, taskRecordRepository.aggregateApprovedTaskRewardRanking());
            case HOME_EARNING_FEED -> List.of();
        };
    }

    /**
     * 读取启用的运营展示数据。展示数据无用户 ID，前台通过来源字段识别其运营属性。
     */
    private List<RankingItemResponse> operationItems(RankingType rankingType) {
        return operationEntryRepository.findByRankingTypeAndEnabledTrueOrderBySortOrderAscIdDesc(rankingType).stream()
                .map(entry -> new RankingItemResponse(
                        entry.getRankingType(),
                        RankingSource.OPERATION,
                        null,
                        entry.getDisplayName(),
                        normalizeAmount(entry.getAmount()),
                        null
                ))
                .toList();
    }

    /**
     * 将真实聚合行转换成前台条目。账号会脱敏展示，避免排行榜暴露完整会员账号。
     */
    private List<RankingItemResponse> toRealItems(RankingType rankingType, List<RealRankingRow> rows) {
        return rows.stream()
                .filter(row -> row.amount() != null && row.amount().compareTo(BigDecimal.ZERO) > 0)
                .map(row -> new RankingItemResponse(
                        rankingType,
                        RankingSource.REAL,
                        row.userId(),
                        maskAccount(row.account()),
                        normalizeAmount(row.amount()),
                        null
                ))
                .toList();
    }

    /**
     * 给最终展示列表重新编号。排名只在展示响应中计算，不回写真实或运营表。
     */
    private List<RankingItemResponse> withRank(List<RankingItemResponse> items) {
        var ranked = new ArrayList<RankingItemResponse>();
        for (int index = 0; index < items.size(); index++) {
            var item = items.get(index);
            ranked.add(new RankingItemResponse(
                    item.rankingType(),
                    item.source(),
                    item.userId(),
                    item.displayName(),
                    item.amount(),
                    index + 1
            ));
        }
        return ranked;
    }

    /**
     * 将后台保存请求写入运营展示实体，并规整文本和金额，保证展示表字段稳定。
     */
    private void fillEntry(OperationRankingEntry entry, SaveOperationRankingEntryRequest request) {
        entry.setRankingType(request.rankingType());
        entry.setDisplayName(request.displayName().trim());
        entry.setAmount(normalizeAmount(request.amount()));
        entry.setSortOrder(request.sortOrder());
        entry.setEnabled(request.enabled());
        entry.setRemark(cleanOptional(request.remark()));
    }

    /**
     * 转换后台运营展示响应，后台需要看到类型、排序、启停和备注以便维护展示数据。
     */
    private OperationRankingEntryResponse toOperationEntryResponse(OperationRankingEntry entry) {
        return new OperationRankingEntryResponse(
                entry.getId(),
                entry.getRankingType(),
                entry.getDisplayName(),
                normalizeAmount(entry.getAmount()),
                entry.getSortOrder(),
                entry.getEnabled(),
                entry.getRemark(),
                entry.getCreatedAt(),
                entry.getUpdatedAt()
        );
    }

    /**
     * 规整展示金额。排行榜金额只用于展示和排序，不参与任何钱包余额计算。
     */
    private BigDecimal normalizeAmount(BigDecimal amount) {
        if (amount == null) {
            return BigDecimal.ZERO;
        }
        return amount.max(BigDecimal.ZERO).stripTrailingZeros();
    }

    /**
     * 规整分页限制，避免前台传入异常 limit 导致接口返回过大列表。
     */
    private int normalizedLimit(int limit) {
        if (limit <= 0) {
            return DEFAULT_LIMIT;
        }
        return Math.min(limit, 100);
    }

    /**
     * 对真实会员账号做轻量脱敏，排行榜展示只保留可识别前后缀，不暴露完整账号。
     */
    private String maskAccount(String account) {
        if (account == null || account.isBlank()) {
            return "用户***";
        }
        var value = account.trim();
        if (value.length() <= 4) {
            return value.charAt(0) + "***";
        }
        return value.substring(0, 2) + "***" + value.substring(value.length() - 2);
    }

    /**
     * 清理可选备注字段，避免空白字符串污染后台运营展示配置。
     */
    private String cleanOptional(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}