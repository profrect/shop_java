package com.taskmall.commission;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;

public interface CommissionRecordRepository extends JpaRepository<CommissionRecord, Long> {

    /**
     * 汇总已结算返佣金额，报表用它衡量邀请体系产生的奖励成本。
     */
    @Query("select coalesce(sum(commissionRecord.amount), 0) from CommissionRecord commissionRecord where commissionRecord.status = :status")
    BigDecimal sumAmountByStatus(CommissionRecordStatus status);

    /**
     * 按返佣状态统计记录数，后续扩展待审核或撤销时仍可复用该口径。
     */
    long countByStatus(CommissionRecordStatus status);

    /**
     * 判断来源业务是否已经返佣，用于保证同一任务记录只结算一次上级奖励。
     */
    boolean existsBySourceBizNo(String sourceBizNo);

    /**
     * 查询当前用户返佣记录，前台账户页按倒序展示最近收益。
     */
    List<CommissionRecord> findByUserIdOrderByIdDesc(Long userId);

    /**
     * 查询指定状态的返佣记录，后台团队返佣报表用它聚合上级收益和下级收益基数。
     */
    List<CommissionRecord> findByStatus(CommissionRecordStatus status);
}