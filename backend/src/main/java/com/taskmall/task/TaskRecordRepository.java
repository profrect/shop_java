package com.taskmall.task;

import com.taskmall.ranking.RealRankingRow;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * 任务记录仓储，承载领取、提交和结算状态的查询与行锁读取。
 */
public interface TaskRecordRepository extends JpaRepository<TaskRecord, Long> {

    /**
     * 按任务记录状态统计数量，报表用它区分待提交、已提交和已结算任务规模。
     */
    long countByStatus(TaskRecordStatus status);

    /**
     * 统计已结算任务收益总额，报表用它衡量平台任务发放成本。
     */
    @Query("select coalesce(sum(taskRecord.reward), 0) from TaskRecord taskRecord where taskRecord.status = :status")
    BigDecimal sumRewardByStatus(TaskRecordStatus status);

    /**
     * 倒序查询用户任务记录，前台展示最近领取和提交结果。
     */
    List<TaskRecord> findByUserIdOrderByIdDesc(Long userId);

    /**
     * 判断用户是否已领取过某任务，避免同一任务重复领取导致重复收益。
     */
    boolean existsByUserIdAndTaskId(Long userId, Long taskId);

    /**
     * 统计当天领取数量，用于执行 VIP 每日任务额度限制。
     */
    long countByUserIdAndCreatedAtGreaterThanEqual(Long userId, Instant startedAt);

    /**
     * 统计当天某个任务被领取的数量，用于执行任务级每日发放上限。
     */
    long countByTaskIdAndCreatedAtGreaterThanEqual(Long taskId, Instant startedAt);

    /**
     * 提交或结算任务时锁定记录，保证状态只能按领取到提交到通过的顺序推进。
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select taskRecord from TaskRecord taskRecord where taskRecord.id = :id")
    Optional<TaskRecord> findLockedById(Long id);

    /**
     * 聚合真实任务收益榜，只统计已结算任务记录，运营展示数据不会进入该真实口径。
     */
    @Query("""
            select new com.taskmall.ranking.RealRankingRow(taskRecord.userId, appUser.account, coalesce(sum(taskRecord.reward), 0))
            from TaskRecord taskRecord
            join User appUser on appUser.id = taskRecord.userId
            where taskRecord.status = com.taskmall.task.TaskRecordStatus.APPROVED
            group by taskRecord.userId, appUser.account
            order by coalesce(sum(taskRecord.reward), 0) desc, taskRecord.userId desc
            """)
    List<RealRankingRow> aggregateApprovedTaskRewardRanking();
}