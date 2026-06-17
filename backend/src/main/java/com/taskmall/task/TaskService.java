package com.taskmall.task;

import com.taskmall.commission.CommissionService;
import com.taskmall.common.BusinessException;
import com.taskmall.task.dto.SaveTaskRequest;
import com.taskmall.task.dto.SubmitTaskRequest;
import com.taskmall.task.dto.TaskRecordResponse;
import com.taskmall.task.dto.TaskResponse;
import com.taskmall.user.User;
import com.taskmall.user.UserRepository;
import com.taskmall.vip.VipLevelRepository;
import com.taskmall.wallet.WalletService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 任务业务服务，负责后台任务配置、用户领取、提交和收益结算的完整闭环。
 */
@Service
public class TaskService {

    private final MallTaskRepository taskRepository;
    private final TaskRecordRepository recordRepository;
    private final UserRepository userRepository;
    private final VipLevelRepository vipLevelRepository;
    private final WalletService walletService;
    private final CommissionService commissionService;

    public TaskService(
            MallTaskRepository taskRepository,
            TaskRecordRepository recordRepository,
            UserRepository userRepository,
            VipLevelRepository vipLevelRepository,
            WalletService walletService,
            CommissionService commissionService
    ) {
        this.taskRepository = taskRepository;
        this.recordRepository = recordRepository;
        this.userRepository = userRepository;
        this.vipLevelRepository = vipLevelRepository;
        this.walletService = walletService;
        this.commissionService = commissionService;
    }

    /**
     * 查询前台任务大厅。未登录用户只看任务配置，已登录用户额外看到自己的领取状态。
     */
    @Transactional(readOnly = true)
    public List<TaskResponse> visibleTasks(Long userId) {
        var tasks = taskRepository.findByStatusOrderByIdDesc(TaskStatus.ENABLED);
        return toTaskResponses(tasks, userId);
    }

    /**
     * 查询后台任务配置列表，后台需要看到启用和停用的全部任务。
     */
    @Transactional(readOnly = true)
    public List<TaskResponse> adminTasks() {
        return toTaskResponses(taskRepository.findAllByOrderByIdDesc(), null);
    }

    /**
     * 创建任务配置。奖励在领取时会被快照到任务记录中，后续后台改价不影响已领取任务。
     */
    @Transactional
    public TaskResponse createTask(SaveTaskRequest request) {
        var task = new MallTask();
        fillTask(task, request);
        return toTaskResponse(taskRepository.save(task), null);
    }

    /**
     * 更新任务配置。这里只影响后续领取，已领取记录继续按领取时的奖励结算。
     */
    @Transactional
    public TaskResponse updateTask(Long taskId, SaveTaskRequest request) {
        var task = taskRepository.findLockedById(taskId)
                .orElseThrow(() -> new BusinessException("TASK_NOT_FOUND", "任务不存在"));
        fillTask(task, request);
        return toTaskResponse(taskRepository.save(task), null);
    }

    /**
     * 用户领取任务。任务、用户和钱包按固定顺序加锁，保证等级、额度、库存、余额门槛和收益快照在同一事务内稳定。
     */
    @Transactional
    public TaskRecordResponse claimTask(Long userId, Long taskId) {
        var task = taskRepository.findLockedById(taskId)
                .orElseThrow(() -> new BusinessException("TASK_NOT_FOUND", "任务不存在"));
        if (task.getStatus() != TaskStatus.ENABLED) {
            throw new BusinessException("TASK_DISABLED", "任务已下架");
        }

        var user = lockUser(userId);
        ensureTaskEnabled(user);
        ensureVipEligible(user, task);
        ensureNotClaimed(userId, taskId);
        ensureDailyLimit(user);
        ensureTaskDailyLimit(task);
        ensureBalanceEligible(userId, task);

        var record = new TaskRecord();
        record.setUserId(userId);
        record.setTaskId(taskId);
        record.setReward(calculateClaimReward(user, task));
        record.setStatus(TaskRecordStatus.CLAIMED);
        return toRecordResponse(recordRepository.save(record), Map.of(task.getId(), task));
    }

    /**
     * 用户提交任务并自动结算收益。提交、状态变更、钱包入账和账变流水在同一事务内完成。
     */
    @Transactional
    public TaskRecordResponse submitTask(Long userId, Long recordId, SubmitTaskRequest request) {
        var record = recordRepository.findLockedById(recordId)
                .orElseThrow(() -> new BusinessException("TASK_RECORD_NOT_FOUND", "任务记录不存在"));
        ensureRecordOwner(record, userId);
        if (record.getStatus() != TaskRecordStatus.CLAIMED) {
            throw new BusinessException("TASK_RECORD_FINISHED", "任务已提交或已结算");
        }

        var task = taskRepository.findById(record.getTaskId())
                .orElseThrow(() -> new BusinessException("TASK_NOT_FOUND", "任务不存在"));
        var now = Instant.now();
        record.setSubmitNote(cleanNote(request.note()));
        record.setSubmittedAt(now);
        record.setReviewedAt(now);
        record.setStatus(TaskRecordStatus.APPROVED);

        // MVP 阶段采用提交即自动结算：状态、本人收益和上级返佣同事务提交，避免任务完成后资金链路不一致。
        var taskRewardBizNo = "TASK_RECORD_" + record.getId();
        walletService.creditTaskReward(userId, taskRewardBizNo, record.getReward());
        commissionService.settleTaskCommission(userId, taskRewardBizNo, record.getReward());
        return toRecordResponse(recordRepository.save(record), Map.of(task.getId(), task));
    }

    /**
     * 查询当前用户任务记录，给前台展示领取、提交和到账结果。
     */
    @Transactional(readOnly = true)
    public List<TaskRecordResponse> myRecords(Long userId) {
        var records = recordRepository.findByUserIdOrderByIdDesc(userId);
        var tasks = tasksById(records.stream().map(TaskRecord::getTaskId).toList());
        return records.stream()
                .map(record -> toRecordResponse(record, tasks))
                .toList();
    }

    /**
     * 将任务配置请求写入实体，统一清理空白字符并规范化金额。
     */
    private void fillTask(MallTask task, SaveTaskRequest request) {
        task.setTitle(request.title().trim());
        task.setDescription(cleanNote(request.description()));
        task.setReward(normalizeAmount(request.reward()));
        task.setRewardMode(request.rewardMode());
        task.setRequiredVipLevel(request.requiredVipLevel());
        task.setDailyClaimLimit(request.dailyClaimLimit());
        task.setMinAvailableBalance(normalizeNonNegativeAmount(request.minAvailableBalance(), "INVALID_TASK_BALANCE", "最低余额不能小于 0"));
        task.setStatus(request.status());
    }

    /**
     * 锁定用户行，领取任务时用于保护每日额度，购买 VIP 时用于保护等级流转。
     */
    private User lockUser(Long userId) {
        return userRepository.findLockedById(userId)
                .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "用户不存在"));
    }

    /**
     * 校验会员是否允许领取任务。后台关闭后只阻断后续领取，不影响已领取记录提交和结算。
     */
    private void ensureTaskEnabled(User user) {
        if (!Boolean.TRUE.equals(user.getTaskEnabled())) {
            throw new BusinessException("TASK_DISABLED_BY_ADMIN", "该会员任务功能已被后台关闭");
        }
    }

    /**
     * 校验用户 VIP 等级是否满足任务门槛，避免低等级用户绕过前端直接领取高等级任务。
     */
    private void ensureVipEligible(User user, MallTask task) {
        if (user.getVipLevel() < task.getRequiredVipLevel()) {
            throw new BusinessException("VIP_LEVEL_REQUIRED", "VIP 等级不足");
        }
    }

    /**
     * 校验用户没有领取过同一个任务，防止同一任务被重复结算。
     */
    private void ensureNotClaimed(Long userId, Long taskId) {
        if (recordRepository.existsByUserIdAndTaskId(userId, taskId)) {
            throw new BusinessException("TASK_ALREADY_CLAIMED", "任务已领取");
        }
    }

    /**
     * 校验 VIP 每日任务额度。用户行锁已持有，因此并发领取不会突破当天上限。
     */
    private void ensureDailyLimit(User user) {
        var vipLevel = vipLevelRepository.findByLevelNoAndEnabledTrue(user.getVipLevel())
                .orElseThrow(() -> new BusinessException("VIP_CONFIG_NOT_FOUND", "VIP 配置不存在"));
        var claimedToday = recordRepository.countByUserIdAndCreatedAtGreaterThanEqual(user.getId(), startOfToday());
        if (claimedToday >= vipLevel.getDailyTaskLimit()) {
            throw new BusinessException("DAILY_TASK_LIMIT_REACHED", "今日任务额度已用完");
        }
    }

    /**
     * 校验单个任务的每日发放上限。任务行锁已持有，因此并发领取同一任务不会突破配置库存。
     */
    private void ensureTaskDailyLimit(MallTask task) {
        if (task.getDailyClaimLimit() == null || task.getDailyClaimLimit() <= 0) {
            return;
        }
        var claimedToday = recordRepository.countByTaskIdAndCreatedAtGreaterThanEqual(task.getId(), startOfToday());
        if (claimedToday >= task.getDailyClaimLimit()) {
            throw new BusinessException("TASK_DAILY_LIMIT_REACHED", "该任务今日额度已用完");
        }
    }

    /**
     * 校验任务最低余额门槛。这里只读取可用余额做领取准入，不冻结或扣减用户资金。
     */
    private void ensureBalanceEligible(Long userId, MallTask task) {
        if (task.getMinAvailableBalance() == null || task.getMinAvailableBalance().compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        var availableBalance = walletService.lockedAvailableBalance(userId);
        if (availableBalance.compareTo(task.getMinAvailableBalance()) < 0) {
            throw new BusinessException("TASK_BALANCE_REQUIRED", "可用余额未达到任务领取门槛");
        }
    }

    /**
     * 计算领取时的最终收益并快照到任务记录，后续任务或 VIP 配置变更不影响已领取记录。
     */
    private BigDecimal calculateClaimReward(User user, MallTask task) {
        var baseReward = task.getReward();
        if (task.getRewardMode() != TaskRewardMode.VIP_BONUS) {
            return baseReward;
        }
        var vipRate = vipLevelRepository.findByLevelNoAndEnabledTrue(user.getVipLevel())
                .map(level -> level.getCommissionRate())
                .orElse(BigDecimal.ZERO);
        return baseReward.multiply(BigDecimal.ONE.add(vipRate)).setScale(8, RoundingMode.DOWN).stripTrailingZeros();
    }

    /**
     * 校验任务记录归属，防止用户提交或结算他人的任务记录。
     */
    private void ensureRecordOwner(TaskRecord record, Long userId) {
        if (!record.getUserId().equals(userId)) {
            throw new BusinessException("TASK_RECORD_FORBIDDEN", "不能操作他人的任务记录");
        }
    }

    /**
     * 计算当天开始时间，任务额度按服务器时区的自然日统计。
     */
    private Instant startOfToday() {
        var zoneId = ZoneId.systemDefault();
        return LocalDate.now(zoneId).atStartOfDay(zoneId).toInstant();
    }

    /**
     * 按任务 ID 批量读取任务配置，任务记录列表用它补齐任务标题。
     */
    private Map<Long, MallTask> tasksById(List<Long> taskIds) {
        if (taskIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return taskRepository.findAllById(taskIds).stream()
                .collect(Collectors.toMap(MallTask::getId, Function.identity()));
    }

    /**
     * 将任务配置列表转换为响应模型，并合并当前用户的领取记录状态。
     */
    private List<TaskResponse> toTaskResponses(List<MallTask> tasks, Long userId) {
        var recordsByTaskId = recordsByTaskId(userId);
        return tasks.stream()
                .map(task -> toTaskResponse(task, recordsByTaskId.get(task.getId())))
                .toList();
    }

    /**
     * 将当前用户的任务记录按任务 ID 聚合，方便任务大厅展示领取状态。
     */
    private Map<Long, TaskRecord> recordsByTaskId(Long userId) {
        if (userId == null) {
            return Collections.emptyMap();
        }
        return recordRepository.findByUserIdOrderByIdDesc(userId).stream()
                .collect(Collectors.toMap(TaskRecord::getTaskId, Function.identity(), (first, ignored) -> first));
    }

    /**
     * 将任务实体转换为响应模型，不携带用户领取状态。
     */
    private TaskResponse toTaskResponse(MallTask task, TaskRecord record) {
        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getReward(),
                task.getRewardMode(),
                task.getRequiredVipLevel(),
                task.getDailyClaimLimit(),
                task.getMinAvailableBalance(),
                task.getStatus(),
                record == null ? null : record.getId(),
                record == null ? null : record.getStatus(),
                task.getCreatedAt()
        );
    }

    /**
     * 将任务记录转换为响应模型，并补充任务标题方便前台直接展示。
     */
    private TaskRecordResponse toRecordResponse(TaskRecord record, Map<Long, MallTask> tasks) {
        var task = tasks.get(record.getTaskId());
        return new TaskRecordResponse(
                record.getId(),
                record.getTaskId(),
                task == null ? "任务已删除" : task.getTitle(),
                record.getStatus(),
                record.getReward(),
                record.getSubmitNote(),
                record.getSubmittedAt(),
                record.getReviewedAt(),
                record.getCreatedAt()
        );
    }

    /**
     * 清理用户输入的备注或描述，避免空字符串和 null 在数据库里混用。
     */
    private String cleanNote(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    /**
     * 统一校验任务奖励金额，避免零金额或负金额进入收益结算链路。
     */
    private BigDecimal normalizeAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("INVALID_TASK_REWARD", "任务奖励必须大于 0");
        }
        return amount.stripTrailingZeros();
    }

    /**
     * 统一校验任务准入金额门槛，允许 0 表示不设置余额限制。
     */
    private BigDecimal normalizeNonNegativeAmount(BigDecimal amount, String code, String message) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException(code, message);
        }
        return amount.stripTrailingZeros();
    }
}