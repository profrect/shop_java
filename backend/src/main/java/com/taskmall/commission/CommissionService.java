package com.taskmall.commission;

import com.taskmall.user.UserRepository;
import com.taskmall.vip.VipLevelRepository;
import com.taskmall.wallet.WalletService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class CommissionService {

    private final CommissionRecordRepository commissionRecordRepository;
    private final UserRepository userRepository;
    private final VipLevelRepository vipLevelRepository;
    private final WalletService walletService;

    /**
     * 注入返佣、用户、VIP 和钱包依赖，返佣结算需要同时读取团队关系、锁定比例并完成资金入账。
     */
    public CommissionService(
            CommissionRecordRepository commissionRecordRepository,
            UserRepository userRepository,
            VipLevelRepository vipLevelRepository,
            WalletService walletService
    ) {
        this.commissionRecordRepository = commissionRecordRepository;
        this.userRepository = userRepository;
        this.vipLevelRepository = vipLevelRepository;
        this.walletService = walletService;
    }

    /**
     * 在下级任务收益结算后尝试给直属上级返佣。没有上级、比例为零或金额过小时直接跳过，避免产生无意义流水。
     */
    @Transactional
    public void settleTaskCommission(Long sourceUserId, String sourceBizNo, BigDecimal baseAmount) {
        if (commissionRecordRepository.existsBySourceBizNo(sourceBizNo)) {
            return;
        }

        var sourceUser = userRepository.findById(sourceUserId).orElse(null);
        if (sourceUser == null || sourceUser.getParentId() == null) {
            return;
        }

        var parent = userRepository.findById(sourceUser.getParentId()).orElse(null);
        if (parent == null || !Boolean.TRUE.equals(parent.getUpgradeRebateEnabled())) {
            return;
        }

        var rate = vipLevelRepository.findByLevelNoAndEnabledTrue(parent.getVipLevel())
                .map(level -> level.getCommissionRate())
                .orElse(BigDecimal.ZERO);
        if (rate.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }

        var commissionAmount = baseAmount.multiply(rate).setScale(8, RoundingMode.DOWN).stripTrailingZeros();
        if (commissionAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }

        var record = new CommissionRecord();
        record.setUserId(parent.getId());
        record.setSourceUserId(sourceUserId);
        record.setSourceBizNo(sourceBizNo);
        record.setBaseAmount(baseAmount);
        record.setRate(rate);
        record.setAmount(commissionAmount);
        commissionRecordRepository.save(record);

        // 返佣记录和钱包入账处于同一事务，避免出现前台可见返佣但钱包未到账。
        walletService.creditInviteCommission(parent.getId(), sourceBizNo, commissionAmount);
    }

    /**
     * 查询当前用户返佣记录，账户页用于展示邀请收益来源和到账金额。
     */
    @Transactional(readOnly = true)
    public List<CommissionRecordResponse> myRecords(Long userId) {
        return commissionRecordRepository.findByUserIdOrderByIdDesc(userId).stream()
                .map(CommissionRecordResponse::from)
                .toList();
    }
}