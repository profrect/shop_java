package com.taskmall.lottery;

import com.taskmall.common.BusinessException;
import com.taskmall.lottery.dto.DesignateLotteryPrizeRequest;
import com.taskmall.lottery.dto.LotteryConfigResponse;
import com.taskmall.lottery.dto.LotteryDesignatedPrizeResponse;
import com.taskmall.lottery.dto.LotteryPrizeResponse;
import com.taskmall.lottery.dto.LotteryRecordResponse;
import com.taskmall.lottery.dto.LotteryStatusResponse;
import com.taskmall.lottery.dto.SaveLotteryConfigRequest;
import com.taskmall.lottery.dto.SaveLotteryPrizeRequest;
import com.taskmall.user.User;
import com.taskmall.user.UserRepository;
import com.taskmall.wallet.WalletService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 抽奖业务服务，负责免费抽奖次数、奖品库存、指定中奖和余额奖励入账。
 */
@Service
public class LotteryService {

    private static final ZoneId BUSINESS_ZONE = ZoneId.of("Asia/Shanghai");

    private final LotteryConfigRepository configRepository;
    private final LotteryPrizeRepository prizeRepository;
    private final LotteryRecordRepository recordRepository;
    private final LotteryDesignatedPrizeRepository designatedPrizeRepository;
    private final UserRepository userRepository;
    private final WalletService walletService;
    private final Random random = new Random();

    /**
     * 注入抽奖配置、奖品、记录、指定中奖、用户和钱包服务，保证抽奖和资金发放按统一事务边界编排。
     */
    public LotteryService(
            LotteryConfigRepository configRepository,
            LotteryPrizeRepository prizeRepository,
            LotteryRecordRepository recordRepository,
            LotteryDesignatedPrizeRepository designatedPrizeRepository,
            UserRepository userRepository,
            WalletService walletService
    ) {
        this.configRepository = configRepository;
        this.prizeRepository = prizeRepository;
        this.recordRepository = recordRepository;
        this.designatedPrizeRepository = designatedPrizeRepository;
        this.userRepository = userRepository;
        this.walletService = walletService;
    }

    /**
     * 查询当前用户抽奖状态。每日次数口径固定业务时区，奖池和记录全部以后端实时数据为准。
     */
    @Transactional(readOnly = true)
    public LotteryStatusResponse status(Long userId) {
        var config = currentConfig();
        var usedDrawsToday = countUsedDrawsToday(userId);
        var remainingDraws = Math.max(config.getDailyDrawLimit() - usedDrawsToday, 0);
        var prizes = prizeRepository.findByEnabledTrueOrderByIdAsc().stream().map(this::toPrizeResponse).toList();
        var recentRecords = recordRepository.findTop30ByUserIdOrderByIdDesc(userId);
        var accountMap = accountMap(recentRecords.stream().map(LotteryRecord::getUserId).toList());
        return new LotteryStatusResponse(
                toConfigResponse(config),
                usedDrawsToday,
                remainingDraws,
                prizes,
                recentRecords.stream().map(record -> toRecordResponse(record, accountMap)).toList()
        );
    }

    /**
     * 当前用户执行免费抽奖。用户行锁保护每日次数，奖池行锁保护库存，余额奖通过钱包流水幂等入账。
     */
    @Transactional
    public LotteryRecordResponse draw(Long userId) {
        var user = userRepository.findLockedById(userId)
                .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "用户不存在"));
        var config = currentConfig();
        if (!Boolean.TRUE.equals(config.getEnabled())) {
            throw new BusinessException("LOTTERY_DISABLED", "抽奖暂未开放");
        }
        ensureDailyLimit(userId, config);

        var designatedPrize = designatedPrizeRepository.findFirstByUserIdAndUsedFalseOrderByIdAsc(userId).orElse(null);
        var prize = designatedPrize == null ? pickPrizeByWeight() : lockedDesignatedPrize(designatedPrize);
        consumeStockIfNeeded(prize);

        var record = createRecord(userId, prize, designatedPrize != null);
        var savedRecord = recordRepository.save(record);

        if (designatedPrize != null) {
            designatedPrize.setUsed(true);
            designatedPrize.setUsedRecordId(savedRecord.getId());
            designatedPrize.setUsedAt(Instant.now());
            designatedPrizeRepository.save(designatedPrize);
        }

        // 抽奖记录必须先落库，余额类奖品才按记录业务号入账；非余额奖只保留中奖结果，不触碰钱包。
        if (prize.getPrizeType() == LotteryPrizeType.BALANCE && savedRecord.getAmount().compareTo(BigDecimal.ZERO) > 0) {
            walletService.creditLotteryReward(userId, savedRecord.getBizNo(), savedRecord.getAmount());
        }
        return toRecordResponse(savedRecord, Map.of(userId, user.getAccount()));
    }

    /**
     * 后台查询抽奖配置。老库缺失初始化数据时自动创建默认配置，保证页面可直接维护。
     */
    @Transactional
    public LotteryConfigResponse adminConfig() {
        return toConfigResponse(currentConfig());
    }

    /**
     * 后台保存抽奖配置。每日次数和启停只影响后续抽奖，不改写已有记录。
     */
    @Transactional
    public LotteryConfigResponse saveConfig(SaveLotteryConfigRequest request) {
        var config = lockedConfig();
        config.setDailyDrawLimit(request.dailyDrawLimit());
        config.setEnabled(request.enabled());
        config.setDescription(cleanOptional(request.description()));
        return toConfigResponse(configRepository.save(config));
    }

    /**
     * 后台查询全部奖品配置，包含启用和停用奖品，方便运营恢复历史奖项。
     */
    @Transactional(readOnly = true)
    public List<LotteryPrizeResponse> adminPrizes() {
        return prizeRepository.findAllByOrderByIdDesc().stream().map(this::toPrizeResponse).toList();
    }

    /**
     * 后台新增抽奖奖品。新增奖品只影响后续抽奖，历史抽奖记录已保存奖品快照。
     */
    @Transactional
    public LotteryPrizeResponse createPrize(SaveLotteryPrizeRequest request) {
        var prize = new LotteryPrize();
        fillPrize(prize, request);
        return toPrizeResponse(prizeRepository.save(prize));
    }

    /**
     * 后台更新抽奖奖品。奖品行锁防止配置更新和抽奖库存扣减并发覆盖。
     */
    @Transactional
    public LotteryPrizeResponse updatePrize(Long prizeId, SaveLotteryPrizeRequest request) {
        var prize = prizeRepository.findLockedById(prizeId)
                .orElseThrow(() -> new BusinessException("LOTTERY_PRIZE_NOT_FOUND", "抽奖奖品不存在"));
        fillPrize(prize, request);
        return toPrizeResponse(prizeRepository.save(prize));
    }

    /**
     * 后台指定用户下一次中奖。指定中奖只创建待消费记录，真正发奖仍由用户下一次抽奖链路执行。
     */
    @Transactional
    public LotteryDesignatedPrizeResponse designatePrize(Long adminId, DesignateLotteryPrizeRequest request) {
        var user = userRepository.findById(request.userId())
                .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "用户不存在"));
        var prize = prizeRepository.findById(request.prizeId())
                .orElseThrow(() -> new BusinessException("LOTTERY_PRIZE_NOT_FOUND", "抽奖奖品不存在"));
        if (!Boolean.TRUE.equals(prize.getEnabled())) {
            throw new BusinessException("LOTTERY_PRIZE_DISABLED", "不能指定停用奖品");
        }

        var designatedPrize = new LotteryDesignatedPrize();
        designatedPrize.setUserId(user.getId());
        designatedPrize.setPrizeId(prize.getId());
        designatedPrize.setRemark(cleanOptional(request.remark()));
        designatedPrize.setCreatedBy(adminId);
        var saved = designatedPrizeRepository.save(designatedPrize);
        return toDesignatedResponse(saved, Map.of(user.getId(), user.getAccount()), Map.of(prize.getId(), prize.getName()));
    }

    /**
     * 后台查询全部抽奖记录，用于核对中奖结果、余额发放和指定中奖消耗情况。
     */
    @Transactional(readOnly = true)
    public List<LotteryRecordResponse> adminRecords() {
        var records = recordRepository.findAllByOrderByIdDesc();
        var accountMap = accountMap(records.stream().map(LotteryRecord::getUserId).toList());
        return records.stream().map(record -> toRecordResponse(record, accountMap)).toList();
    }

    /**
     * 后台查询全部指定中奖记录，展示待消费、已消费和对应抽奖记录。
     */
    @Transactional(readOnly = true)
    public List<LotteryDesignatedPrizeResponse> adminDesignatedPrizes() {
        var designatedPrizes = designatedPrizeRepository.findAllByOrderByIdDesc();
        var accountMap = accountMap(designatedPrizes.stream().map(LotteryDesignatedPrize::getUserId).toList());
        var prizeNameMap = prizeNameMap(designatedPrizes.stream().map(LotteryDesignatedPrize::getPrizeId).toList());
        return designatedPrizes.stream()
                .map(item -> toDesignatedResponse(item, accountMap, prizeNameMap))
                .toList();
    }

    /**
     * 读取当前抽奖配置，缺失时补默认配置，避免环境迁移后抽奖入口无法初始化。
     */
    private LotteryConfig currentConfig() {
        return configRepository.findFirstByOrderByIdAsc().orElseGet(() -> configRepository.save(defaultConfig()));
    }

    /**
     * 后台保存配置时锁定第一条配置，串行化运营配置修改。
     */
    private LotteryConfig lockedConfig() {
        var configs = configRepository.findAllByOrderByIdAsc();
        if (!configs.isEmpty()) {
            return configs.get(0);
        }
        return configRepository.save(defaultConfig());
    }

    /**
     * 创建默认抽奖配置，作为迁移种子缺失时的兜底策略。
     */
    private LotteryConfig defaultConfig() {
        var config = new LotteryConfig();
        config.setDailyDrawLimit(1);
        config.setEnabled(true);
        config.setDescription("每日免费抽奖，余额类奖品中奖后直接进入用户可用余额。");
        return config;
    }

    /**
     * 校验用户今日抽奖次数。用户行锁已持有，因此同一用户并发抽奖会串行进入次数判断。
     */
    private void ensureDailyLimit(Long userId, LotteryConfig config) {
        var usedDrawsToday = countUsedDrawsToday(userId);
        if (usedDrawsToday >= config.getDailyDrawLimit()) {
            throw new BusinessException("LOTTERY_DAILY_LIMIT_REACHED", "今日抽奖次数已用完");
        }
    }

    /**
     * 统计用户今日已抽次数，业务日固定为 Asia/Shanghai 自然日。
     */
    private int countUsedDrawsToday(Long userId) {
        return (int) recordRepository.countByUserIdAndCreatedAtGreaterThanEqual(userId, startOfToday());
    }

    /**
     * 获取业务日开始时间，用于每日免费次数统计。
     */
    private Instant startOfToday() {
        return LocalDate.now(BUSINESS_ZONE).atStartOfDay(BUSINESS_ZONE).toInstant();
    }

    /**
     * 按权重从启用奖池随机命中奖品。奖池以写锁读取，避免抽中后库存被其他事务同时扣减。
     */
    private LotteryPrize pickPrizeByWeight() {
        var prizes = prizeRepository.findLockedByEnabledTrueOrderByIdAsc().stream()
                .filter(prize -> prize.getWeight() != null && prize.getWeight() > 0)
                .filter(this::hasStock)
                .toList();
        if (prizes.isEmpty()) {
            throw new BusinessException("LOTTERY_PRIZE_EMPTY", "当前暂无可抽奖品");
        }

        var totalWeight = prizes.stream().mapToInt(LotteryPrize::getWeight).sum();
        var cursor = random.nextInt(totalWeight) + 1;
        for (var prize : prizes) {
            cursor -= prize.getWeight();
            if (cursor <= 0) {
                return prize;
            }
        }
        return prizes.get(prizes.size() - 1);
    }

    /**
     * 锁定后台指定的奖品并重新校验启用和库存，防止指定后奖品被停用或库存耗尽仍然发放。
     */
    private LotteryPrize lockedDesignatedPrize(LotteryDesignatedPrize designatedPrize) {
        var prize = prizeRepository.findLockedById(designatedPrize.getPrizeId())
                .orElseThrow(() -> new BusinessException("LOTTERY_PRIZE_NOT_FOUND", "抽奖奖品不存在"));
        if (!Boolean.TRUE.equals(prize.getEnabled())) {
            throw new BusinessException("LOTTERY_PRIZE_DISABLED", "指定奖品已停用");
        }
        if (!hasStock(prize)) {
            throw new BusinessException("LOTTERY_PRIZE_STOCK_EMPTY", "指定奖品库存不足");
        }
        return prize;
    }

    /**
     * 判断奖品是否还有库存。库存为 0 表示不限量，正数表示需要扣减库存。
     */
    private boolean hasStock(LotteryPrize prize) {
        return prize.getStock() == null || prize.getStock() == 0 || prize.getStock() > 0;
    }

    /**
     * 命中奖品后扣减库存。无限库存不扣减，有限库存必须在奖品行锁内扣减并保存。
     */
    private void consumeStockIfNeeded(LotteryPrize prize) {
        if (prize.getStock() == null || prize.getStock() == 0) {
            return;
        }
        if (prize.getStock() < 0) {
            throw new BusinessException("LOTTERY_PRIZE_STOCK_INVALID", "奖品库存配置异常");
        }
        prize.setStock(prize.getStock() - 1);
        prizeRepository.save(prize);
    }

    /**
     * 创建抽奖记录快照。后续即使奖品配置修改，历史记录仍保留当时中奖结果。
     */
    private LotteryRecord createRecord(Long userId, LotteryPrize prize, boolean specified) {
        var record = new LotteryRecord();
        record.setUserId(userId);
        record.setPrizeId(prize.getId());
        record.setPrizeName(prize.getName());
        record.setPrizeType(prize.getPrizeType());
        record.setAmount(normalizeRecordAmount(prize));
        record.setBizNo(nextBizNo(userId));
        record.setSpecified(specified);
        return record;
    }

    /**
     * 按奖品类型规整记录金额，非余额类奖品不进入钱包，因此金额统一记为 0。
     */
    private BigDecimal normalizeRecordAmount(LotteryPrize prize) {
        if (prize.getPrizeType() != LotteryPrizeType.BALANCE) {
            return BigDecimal.ZERO;
        }
        if (prize.getAmount() == null || prize.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("LOTTERY_PRIZE_AMOUNT_INVALID", "余额奖品金额必须大于 0");
        }
        return prize.getAmount().stripTrailingZeros();
    }

    /**
     * 将后台请求写入奖品配置，统一校验金额、权重、库存和可选文案。
     */
    private void fillPrize(LotteryPrize prize, SaveLotteryPrizeRequest request) {
        prize.setName(request.name().trim());
        prize.setDescription(cleanOptional(request.description()));
        prize.setPrizeType(request.prizeType());
        prize.setAmount(normalizePrizeAmount(request));
        prize.setWeight(request.weight());
        prize.setStock(request.stock());
        prize.setEnabled(request.enabled());
    }

    /**
     * 校验奖品配置金额。余额奖必须大于 0，非余额奖金额统一规整为 0，避免误入资金口径。
     */
    private BigDecimal normalizePrizeAmount(SaveLotteryPrizeRequest request) {
        if (request.prizeType() != LotteryPrizeType.BALANCE) {
            return BigDecimal.ZERO;
        }
        if (request.amount() == null || request.amount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("LOTTERY_PRIZE_AMOUNT_INVALID", "余额奖品金额必须大于 0");
        }
        return request.amount().stripTrailingZeros();
    }

    /**
     * 生成抽奖业务号，余额奖钱包流水和抽奖记录共用该业务号做追踪和幂等。
     */
    private String nextBizNo(Long userId) {
        return "LT" + userId + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    /**
     * 批量读取账号映射，前后台记录只保存用户 ID，展示时再补账号。
     */
    private Map<Long, String> accountMap(List<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return Map.of();
        }
        return userRepository.findAllById(userIds).stream()
                .collect(Collectors.toMap(User::getId, User::getAccount, (left, right) -> left));
    }

    /**
     * 批量读取奖品名称映射，指定中奖记录展示使用名称，记录自身只保存奖品 ID。
     */
    private Map<Long, String> prizeNameMap(List<Long> prizeIds) {
        if (prizeIds == null || prizeIds.isEmpty()) {
            return Map.of();
        }
        return prizeRepository.findAllById(prizeIds).stream()
                .collect(Collectors.toMap(LotteryPrize::getId, LotteryPrize::getName, (left, right) -> left));
    }

    /**
     * 清理可选文本字段，避免空白字符串污染配置和后台备注。
     */
    private String cleanOptional(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    /**
     * 转换抽奖配置响应，前台状态和后台配置使用同一份结构。
     */
    private LotteryConfigResponse toConfigResponse(LotteryConfig config) {
        return new LotteryConfigResponse(
                config.getId(),
                config.getDailyDrawLimit(),
                config.getEnabled(),
                config.getDescription(),
                config.getCreatedAt(),
                config.getUpdatedAt()
        );
    }

    /**
     * 转换奖品响应，前台奖池和后台配置列表共用同一份结构。
     */
    private LotteryPrizeResponse toPrizeResponse(LotteryPrize prize) {
        return new LotteryPrizeResponse(
                prize.getId(),
                prize.getName(),
                prize.getDescription(),
                prize.getPrizeType(),
                prize.getAmount(),
                prize.getWeight(),
                prize.getStock(),
                prize.getEnabled(),
                prize.getCreatedAt(),
                prize.getUpdatedAt()
        );
    }

    /**
     * 转换抽奖记录响应，账号缺失时保留用户 ID，避免历史记录展示失败。
     */
    private LotteryRecordResponse toRecordResponse(LotteryRecord record, Map<Long, String> accountMap) {
        return new LotteryRecordResponse(
                record.getId(),
                record.getUserId(),
                accountMap.get(record.getUserId()),
                record.getPrizeId(),
                record.getPrizeName(),
                record.getPrizeType(),
                record.getAmount(),
                record.getBizNo(),
                record.getSpecified(),
                record.getCreatedAt()
        );
    }

    /**
     * 转换指定中奖响应，后台用于核对指定中奖是否已被用户下一次抽奖消费。
     */
    private LotteryDesignatedPrizeResponse toDesignatedResponse(
            LotteryDesignatedPrize designatedPrize,
            Map<Long, String> accountMap,
            Map<Long, String> prizeNameMap
    ) {
        return new LotteryDesignatedPrizeResponse(
                designatedPrize.getId(),
                designatedPrize.getUserId(),
                accountMap.get(designatedPrize.getUserId()),
                designatedPrize.getPrizeId(),
                prizeNameMap.get(designatedPrize.getPrizeId()),
                designatedPrize.getUsed(),
                designatedPrize.getUsedRecordId(),
                designatedPrize.getRemark(),
                designatedPrize.getCreatedBy(),
                designatedPrize.getUsedAt(),
                designatedPrize.getCreatedAt(),
                designatedPrize.getUpdatedAt()
        );
    }
}