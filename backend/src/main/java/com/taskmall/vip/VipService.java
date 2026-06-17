package com.taskmall.vip;

import com.taskmall.common.BusinessException;
import com.taskmall.user.User;
import com.taskmall.user.UserRepository;
import com.taskmall.vip.dto.SaveVipLevelRequest;
import com.taskmall.vip.dto.VipLevelResponse;
import com.taskmall.wallet.WalletService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * VIP 业务服务，负责等级权益展示和用户升级购买。
 */
@Service
public class VipService {

    private final VipLevelRepository vipLevelRepository;
    private final UserRepository userRepository;
    private final WalletService walletService;

    public VipService(
            VipLevelRepository vipLevelRepository,
            UserRepository userRepository,
            WalletService walletService
    ) {
        this.vipLevelRepository = vipLevelRepository;
        this.userRepository = userRepository;
        this.walletService = walletService;
    }

    /**
     * 查询启用的 VIP 等级，未登录用户也可以查看平台权益结构。
     */
    @Transactional(readOnly = true)
    public List<VipLevelResponse> enabledLevels(Long userId) {
        var currentLevel = currentLevel(userId);
        return vipLevelRepository.findByEnabledTrueOrderByLevelNoAsc().stream()
                .map(level -> toResponse(level, currentLevel))
                .toList();
    }

    /**
     * 后台查询全部 VIP 等级配置，包含已停用等级，便于运营恢复或调整配置。
     */
    @Transactional(readOnly = true)
    public List<VipLevelResponse> adminLevels() {
        return vipLevelRepository.findAllByOrderByLevelNoAsc().stream()
                .map(this::toAdminResponse)
                .toList();
    }

    /**
     * 后台保存 VIP 等级配置。按 levelNo 做幂等更新，避免重复创建同一等级导致用户等级口径混乱。
     */
    @Transactional
    public VipLevelResponse saveLevel(SaveVipLevelRequest request) {
        var level = vipLevelRepository.findByLevelNo(request.levelNo())
                .orElseGet(VipLevel::new);
        level.setLevelNo(request.levelNo());
        level.setName(request.name().trim());
        level.setPrice(normalizeNonNegative(request.price(), "VIP_PRICE_INVALID", "VIP 价格不能小于 0"));
        level.setDailyTaskLimit(request.dailyTaskLimit());
        level.setCommissionRate(normalizeNonNegative(request.commissionRate(), "VIP_COMMISSION_INVALID", "收益系数不能小于 0"));
        level.setEnabled(request.enabled());
        return toAdminResponse(vipLevelRepository.save(level));
    }

    /**
     * 用户购买更高 VIP 等级。用户行锁和钱包行锁共同保证等级变化与扣款不会并发错乱。
     */
    @Transactional
    public VipLevelResponse purchase(Long userId, Integer targetLevelNo) {
        var user = userRepository.findLockedById(userId)
                .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "用户不存在"));
        var targetLevel = vipLevelRepository.findByLevelNoAndEnabledTrue(targetLevelNo)
                .orElseThrow(() -> new BusinessException("VIP_LEVEL_NOT_FOUND", "VIP 等级不存在或已停用"));

        ensureUpgradeEnabled(user);
        ensureUpgradeTarget(user, targetLevel);

        // 先扣款再变更等级，任何一步失败都会由事务回滚，避免用户升级成功但未扣款。
        walletService.debitVipUpgrade(userId, "VIP_UPGRADE_" + userId + "_" + targetLevel.getLevelNo(), targetLevel.getPrice());
        user.setVipLevel(targetLevel.getLevelNo());
        userRepository.save(user);

        return toResponse(targetLevel, user.getVipLevel());
    }

    /**
     * 读取当前用户等级，未登录用户按 VIP0 展示可购买状态。
     */
    private Integer currentLevel(Long userId) {
        if (userId == null) {
            return 0;
        }
        return userRepository.findById(userId)
                .map(User::getVipLevel)
                .orElse(0);
    }

    /**
     * 校验会员是否允许购买升级。后台关闭后只阻断后续购买，不影响现有等级。
     */
    private void ensureUpgradeEnabled(User user) {
        if (!Boolean.TRUE.equals(user.getUpgradeRebateEnabled())) {
            throw new BusinessException("VIP_UPGRADE_DISABLED_BY_ADMIN", "该会员 VIP 升级已被后台关闭");
        }
    }

    /**
     * 校验升级目标必须高于当前等级，防止重复购买同级或降级扣款。
     */
    private void ensureUpgradeTarget(User user, VipLevel targetLevel) {
        if (targetLevel.getLevelNo() <= user.getVipLevel()) {
            throw new BusinessException("VIP_LEVEL_NOT_UPGRADABLE", "只能购买更高 VIP 等级");
        }
        if (targetLevel.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("VIP_LEVEL_FREE", "免费等级无需购买");
        }
    }

    /**
     * 转换 VIP 响应，并根据当前等级计算是否为当前持有和是否可购买。
     */
    private VipLevelResponse toResponse(VipLevel level, Integer currentLevel) {
        return new VipLevelResponse(
                level.getId(),
                level.getLevelNo(),
                level.getName(),
                level.getPrice(),
                level.getDailyTaskLimit(),
                level.getCommissionRate(),
                level.getEnabled(),
                level.getLevelNo().equals(currentLevel),
                level.getLevelNo() > currentLevel && level.getPrice().compareTo(BigDecimal.ZERO) > 0,
                level.getCreatedAt()
        );
    }

    /**
     * 转换后台 VIP 响应，后台不绑定某个用户，因此不计算当前持有和可购买状态。
     */
    private VipLevelResponse toAdminResponse(VipLevel level) {
        return new VipLevelResponse(
                level.getId(),
                level.getLevelNo(),
                level.getName(),
                level.getPrice(),
                level.getDailyTaskLimit(),
                level.getCommissionRate(),
                level.getEnabled(),
                false,
                false,
                level.getCreatedAt()
        );
    }

    /**
     * 统一规范化非负金额和比例，防止后台把负数写入升级价格或返佣比例。
     */
    private BigDecimal normalizeNonNegative(BigDecimal value, String code, String message) {
        if (value == null || value.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException(code, message);
        }
        return value.stripTrailingZeros();
    }
}