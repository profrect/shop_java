package com.taskmall.checkin;

import com.taskmall.checkin.dto.CheckinConfigResponse;
import com.taskmall.checkin.dto.CheckinRecordResponse;
import com.taskmall.checkin.dto.CheckinStatusResponse;
import com.taskmall.checkin.dto.SaveCheckinConfigRequest;
import com.taskmall.common.BusinessException;
import com.taskmall.user.UserRepository;
import com.taskmall.wallet.WalletService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 签到业务服务，负责每日签到幂等、奖励入账和后台配置维护。
 */
@Service
public class CheckinService {

    private static final ZoneId BUSINESS_ZONE = ZoneId.of("Asia/Shanghai");

    private final CheckinConfigRepository configRepository;
    private final CheckinRecordRepository recordRepository;
    private final UserRepository userRepository;
    private final WalletService walletService;

    /**
     * 注入签到配置、签到记录、用户和钱包服务，签到奖励统一走钱包账变链路入账。
     */
    public CheckinService(
            CheckinConfigRepository configRepository,
            CheckinRecordRepository recordRepository,
            UserRepository userRepository,
            WalletService walletService
    ) {
        this.configRepository = configRepository;
        this.recordRepository = recordRepository;
        this.userRepository = userRepository;
        this.walletService = walletService;
    }

    /**
     * 查询当前用户签到状态。今日口径固定为业务时区，避免服务器时区差异造成重复签到窗口。
     */
    @Transactional(readOnly = true)
    public CheckinStatusResponse status(Long userId) {
        var today = today();
        var config = currentConfig();
        var todayRecord = recordRepository.findByUserIdAndCheckinDate(userId, today).orElse(null);
        var recentRecords = recordRepository.findTop30ByUserIdOrderByIdDesc(userId);
        var accountMap = accountMap(recentRecords.stream().map(CheckinRecord::getUserId).toList());
        return new CheckinStatusResponse(
                toConfigResponse(config),
                todayRecord != null,
                todayRecord == null ? null : toRecordResponse(todayRecord, accountMap),
                recentRecords.stream().map(record -> toRecordResponse(record, accountMap)).toList()
        );
    }

    /**
     * 用户执行签到。用户行锁和唯一键共同保证同一用户同一天只能成功一次，奖励入账走钱包幂等流水兜底。
     */
    @Transactional
    public CheckinRecordResponse checkin(Long userId) {
        var user = userRepository.findLockedById(userId)
                .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "用户不存在"));
        var config = currentConfig();
        if (!Boolean.TRUE.equals(config.getEnabled())) {
            throw new BusinessException("CHECKIN_DISABLED", "签到暂未开放");
        }

        var today = today();
        if (recordRepository.existsByUserIdAndCheckinDate(userId, today)) {
            throw new BusinessException("CHECKIN_ALREADY_DONE", "今日已签到");
        }

        var rewardAmount = normalizeReward(config.getRewardAmount());
        var record = new CheckinRecord();
        record.setUserId(userId);
        record.setCheckinDate(today);
        record.setRewardAmount(rewardAmount);
        record.setBizNo("CK" + userId + today.toString().replace("-", ""));
        var savedRecord = recordRepository.save(record);

        // 资金入账必须在签到记录保存后执行，钱包流水使用同一业务号保证重复请求不会重复到账。
        walletService.creditCheckinReward(userId, savedRecord.getBizNo(), rewardAmount);
        return toRecordResponse(savedRecord, Map.of(userId, user.getAccount()));
    }

    /**
     * 后台查询签到配置。老库缺失配置时自动补默认值，避免页面无法初始化。
     */
    @Transactional
    public CheckinConfigResponse adminConfig() {
        return toConfigResponse(currentConfig());
    }

    /**
     * 后台保存签到配置。奖励金额只影响后续签到，历史签到记录保留当时金额快照。
     */
    @Transactional
    public CheckinConfigResponse saveConfig(SaveCheckinConfigRequest request) {
        var config = lockedConfig();
        config.setRewardAmount(normalizeReward(request.rewardAmount()));
        config.setEnabled(request.enabled());
        config.setDescription(cleanOptional(request.description()));
        return toConfigResponse(configRepository.save(config));
    }

    /**
     * 后台查询全部签到记录，用于核对用户签到和奖励发放情况。
     */
    @Transactional(readOnly = true)
    public List<CheckinRecordResponse> adminRecords() {
        var records = recordRepository.findAllByOrderByIdDesc();
        var accountMap = accountMap(records.stream().map(CheckinRecord::getUserId).toList());
        return records.stream().map(record -> toRecordResponse(record, accountMap)).toList();
    }

    /**
     * 读取当前签到配置，缺失时用默认配置补齐，保证签到入口有稳定策略。
     */
    private CheckinConfig currentConfig() {
        return configRepository.findFirstByOrderByIdAsc().orElseGet(() -> configRepository.save(defaultConfig()));
    }

    /**
     * 锁定当前签到配置，后台保存时使用它串行化配置变更。
     */
    private CheckinConfig lockedConfig() {
        var configs = configRepository.findAllByOrderByIdAsc();
        if (!configs.isEmpty()) {
            return configs.get(0);
        }
        return configRepository.save(defaultConfig());
    }

    /**
     * 创建默认签到配置，老库升级后没有初始化数据时用它兜底。
     */
    private CheckinConfig defaultConfig() {
        var config = new CheckinConfig();
        config.setRewardAmount(new BigDecimal("0.50"));
        config.setEnabled(true);
        config.setDescription("每日签到固定奖励，签到成功后直接进入用户可用余额。");
        return config;
    }

    /**
     * 获取业务日期。签到按自然日控制，固定业务时区避免跨环境日期口径不一致。
     */
    private LocalDate today() {
        return LocalDate.now(BUSINESS_ZONE);
    }

    /**
     * 校验并规整签到奖励金额，避免零金额或负金额进入钱包入账链路。
     */
    private BigDecimal normalizeReward(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("INVALID_CHECKIN_REWARD", "签到奖励必须大于 0");
        }
        return amount.stripTrailingZeros();
    }

    /**
     * 批量读取账号映射，后台记录展示需要账号，但签到记录只保存稳定用户 ID。
     */
    private Map<Long, String> accountMap(List<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return Map.of();
        }
        return userRepository.findAllById(userIds).stream()
                .collect(Collectors.toMap(user -> user.getId(), Function.identity(), (left, right) -> left))
                .entrySet()
                .stream()
                .collect(Collectors.toMap(Map.Entry::getKey, entry -> entry.getValue().getAccount()));
    }

    /**
     * 清理可选文本字段，空白配置说明统一存为空值，避免后台展示无意义空格。
     */
    private String cleanOptional(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    /**
     * 转换签到配置响应，前台和后台使用同一份配置口径展示。
     */
    private CheckinConfigResponse toConfigResponse(CheckinConfig config) {
        return new CheckinConfigResponse(
                config.getId(),
                config.getRewardAmount(),
                config.getEnabled(),
                config.getDescription(),
                config.getCreatedAt(),
                config.getUpdatedAt()
        );
    }

    /**
     * 转换签到记录响应，账号缺失时保留用户 ID，避免历史记录因账号异常无法展示。
     */
    private CheckinRecordResponse toRecordResponse(CheckinRecord record, Map<Long, String> accountMap) {
        return new CheckinRecordResponse(
                record.getId(),
                record.getUserId(),
                accountMap.get(record.getUserId()),
                record.getCheckinDate(),
                record.getRewardAmount(),
                record.getBizNo(),
                record.getCreatedAt()
        );
    }
}