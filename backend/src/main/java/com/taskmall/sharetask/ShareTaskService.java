package com.taskmall.sharetask;

import com.taskmall.common.BusinessException;
import com.taskmall.sharetask.dto.ReviewShareTaskRecordRequest;
import com.taskmall.sharetask.dto.SaveShareTaskRequest;
import com.taskmall.sharetask.dto.ShareTaskRecordResponse;
import com.taskmall.sharetask.dto.ShareTaskResponse;
import com.taskmall.sharetask.dto.SubmitShareTaskRequest;
import com.taskmall.user.User;
import com.taskmall.user.UserRepository;
import com.taskmall.wallet.WalletService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 分享任务业务服务，负责分享任务配置、用户领取提交、后台审核和奖励入账。
 */
@Service
public class ShareTaskService {

    private final ShareTaskRepository shareTaskRepository;
    private final ShareTaskRecordRepository recordRepository;
    private final UserRepository userRepository;
    private final WalletService walletService;

    /**
     * 注入分享任务、提交记录、用户和钱包服务，审核通过后的奖励统一走钱包账变链路。
     */
    public ShareTaskService(
            ShareTaskRepository shareTaskRepository,
            ShareTaskRecordRepository recordRepository,
            UserRepository userRepository,
            WalletService walletService
    ) {
        this.shareTaskRepository = shareTaskRepository;
        this.recordRepository = recordRepository;
        this.userRepository = userRepository;
        this.walletService = walletService;
    }

    /**
     * 查询前台可见分享任务，登录用户会合并自己的领取和审核状态。
     */
    @Transactional(readOnly = true)
    public List<ShareTaskResponse> visibleTasks(Long userId) {
        return toTaskResponses(shareTaskRepository.findByStatusOrderByIdDesc(ShareTaskStatus.ENABLED), userId);
    }

    /**
     * 查询后台分享任务配置，后台需要看到启用和停用的全部任务。
     */
    @Transactional(readOnly = true)
    public List<ShareTaskResponse> adminTasks() {
        return toTaskResponses(shareTaskRepository.findAllByOrderByIdDesc(), null);
    }

    /**
     * 后台创建分享任务配置，新配置只影响后续领取，不影响已有领取快照。
     */
    @Transactional
    public ShareTaskResponse createTask(SaveShareTaskRequest request) {
        var task = new ShareTask();
        fillTask(task, request);
        return toTaskResponse(shareTaskRepository.save(task), null);
    }

    /**
     * 后台更新分享任务配置。已领取记录继续按领取时快照的奖励等待审核。
     */
    @Transactional
    public ShareTaskResponse updateTask(Long taskId, SaveShareTaskRequest request) {
        var task = shareTaskRepository.findLockedById(taskId)
                .orElseThrow(() -> new BusinessException("SHARE_TASK_NOT_FOUND", "分享任务不存在"));
        fillTask(task, request);
        return toTaskResponse(shareTaskRepository.save(task), null);
    }

    /**
     * 用户领取分享任务。任务行锁、用户行锁和唯一键共同防止重复领取和突破每日发放上限。
     */
    @Transactional
    public ShareTaskRecordResponse claimTask(Long userId, Long taskId) {
        var task = shareTaskRepository.findLockedById(taskId)
                .orElseThrow(() -> new BusinessException("SHARE_TASK_NOT_FOUND", "分享任务不存在"));
        if (task.getStatus() != ShareTaskStatus.ENABLED) {
            throw new BusinessException("SHARE_TASK_DISABLED", "分享任务已下架");
        }

        var user = lockUser(userId);
        ensureVipEligible(user, task);
        ensureNotClaimed(userId, taskId);
        ensureTaskDailyLimit(task);

        var record = new ShareTaskRecord();
        record.setUserId(userId);
        record.setShareTaskId(taskId);
        record.setReward(normalizeAmount(task.getReward()));
        record.setStatus(ShareTaskRecordStatus.CLAIMED);
        record.setBizNo(nextBizNo(userId));
        return toRecordResponse(recordRepository.save(record), Map.of(task.getId(), task), Map.of(user.getId(), user.getAccount()));
    }

    /**
     * 用户提交分享凭证。提交后进入待审核状态，资金不变，必须等待后台审核通过才入账。
     */
    @Transactional
    public ShareTaskRecordResponse submitTask(Long userId, Long recordId, SubmitShareTaskRequest request) {
        var record = recordRepository.findLockedById(recordId)
                .orElseThrow(() -> new BusinessException("SHARE_TASK_RECORD_NOT_FOUND", "分享任务记录不存在"));
        ensureRecordOwner(record, userId);
        if (record.getStatus() != ShareTaskRecordStatus.CLAIMED && record.getStatus() != ShareTaskRecordStatus.REJECTED) {
            throw new BusinessException("SHARE_TASK_RECORD_NOT_SUBMITTABLE", "当前状态不能提交分享凭证");
        }
        if (isBlank(request.proofText()) && isBlank(request.proofImageUrl())) {
            throw new BusinessException("SHARE_TASK_PROOF_REQUIRED", "请提交分享链接、说明或截图地址");
        }

        record.setProofText(cleanOptional(request.proofText()));
        record.setProofImageUrl(cleanOptional(request.proofImageUrl()));
        record.setStatus(ShareTaskRecordStatus.SUBMITTED);
        record.setReviewRemark(null);
        record.setReviewedBy(null);
        record.setReviewedAt(null);
        record.setSubmittedAt(Instant.now());

        var tasks = tasksById(List.of(record.getShareTaskId()));
        var accountMap = accountMap(List.of(record.getUserId()));
        return toRecordResponse(recordRepository.save(record), tasks, accountMap);
    }

    /**
     * 查询当前用户分享任务记录，前台展示领取、提交和审核结果。
     */
    @Transactional(readOnly = true)
    public List<ShareTaskRecordResponse> myRecords(Long userId) {
        var records = recordRepository.findByUserIdOrderByIdDesc(userId);
        var tasks = tasksById(records.stream().map(ShareTaskRecord::getShareTaskId).toList());
        var accountMap = accountMap(records.stream().map(ShareTaskRecord::getUserId).toList());
        return records.stream().map(record -> toRecordResponse(record, tasks, accountMap)).toList();
    }

    /**
     * 后台查询全部分享任务记录，用于审核用户提交的分享凭证。
     */
    @Transactional(readOnly = true)
    public List<ShareTaskRecordResponse> adminRecords() {
        var records = recordRepository.findAllByOrderByIdDesc();
        var tasks = tasksById(records.stream().map(ShareTaskRecord::getShareTaskId).toList());
        var accountMap = accountMap(records.stream().map(ShareTaskRecord::getUserId).toList());
        return records.stream().map(record -> toRecordResponse(record, tasks, accountMap)).toList();
    }

    /**
     * 后台审核通过分享任务。状态变更和钱包奖励入账在同一事务内完成，业务号兜底防止重复发奖。
     */
    @Transactional
    public ShareTaskRecordResponse approveRecord(Long adminId, Long recordId, ReviewShareTaskRecordRequest request) {
        var record = recordRepository.findLockedById(recordId)
                .orElseThrow(() -> new BusinessException("SHARE_TASK_RECORD_NOT_FOUND", "分享任务记录不存在"));
        if (record.getStatus() != ShareTaskRecordStatus.SUBMITTED) {
            throw new BusinessException("SHARE_TASK_RECORD_REVIEWED", "分享任务记录不能重复审核");
        }

        record.setStatus(ShareTaskRecordStatus.APPROVED);
        record.setReviewRemark(cleanOptional(request.remark()));
        record.setReviewedBy(adminId);
        record.setReviewedAt(Instant.now());

        // 分享任务奖励属于审核后发放类资金变动，必须先确认状态再走钱包流水幂等入账。
        walletService.creditShareTaskReward(record.getUserId(), record.getBizNo(), record.getReward());
        var saved = recordRepository.save(record);
        return toRecordResponse(saved, tasksById(List.of(saved.getShareTaskId())), accountMap(List.of(saved.getUserId())));
    }

    /**
     * 后台驳回分享任务。驳回只改变审核状态和备注，不触发任何余额变动。
     */
    @Transactional
    public ShareTaskRecordResponse rejectRecord(Long adminId, Long recordId, ReviewShareTaskRecordRequest request) {
        var record = recordRepository.findLockedById(recordId)
                .orElseThrow(() -> new BusinessException("SHARE_TASK_RECORD_NOT_FOUND", "分享任务记录不存在"));
        if (record.getStatus() != ShareTaskRecordStatus.SUBMITTED) {
            throw new BusinessException("SHARE_TASK_RECORD_REVIEWED", "分享任务记录不能重复审核");
        }

        record.setStatus(ShareTaskRecordStatus.REJECTED);
        record.setReviewRemark(cleanOptional(request.remark()));
        record.setReviewedBy(adminId);
        record.setReviewedAt(Instant.now());
        var saved = recordRepository.save(record);
        return toRecordResponse(saved, tasksById(List.of(saved.getShareTaskId())), accountMap(List.of(saved.getUserId())));
    }

    /**
     * 将后台请求写入分享任务配置，统一清理文本并规整奖励金额。
     */
    private void fillTask(ShareTask task, SaveShareTaskRequest request) {
        task.setTitle(request.title().trim());
        task.setDescription(cleanOptional(request.description()));
        task.setReward(normalizeAmount(request.reward()));
        task.setRequiredVipLevel(request.requiredVipLevel());
        task.setDailyClaimLimit(request.dailyClaimLimit());
        task.setProofRequirement(cleanOptional(request.proofRequirement()));
        task.setStatus(request.status());
    }

    /**
     * 锁定用户行，领取分享任务时用于保护 VIP 等级读取和后续扩展的用户日额度。
     */
    private User lockUser(Long userId) {
        return userRepository.findLockedById(userId)
                .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "用户不存在"));
    }

    /**
     * 校验用户 VIP 等级满足分享任务门槛，避免低等级用户绕过前端领取高等级分享任务。
     */
    private void ensureVipEligible(User user, ShareTask task) {
        if (user.getVipLevel() < task.getRequiredVipLevel()) {
            throw new BusinessException("VIP_LEVEL_REQUIRED", "VIP 等级不足");
        }
    }

    /**
     * 校验用户没有领取过同一个分享任务，保证同一分享任务最多进入一次审核发奖流程。
     */
    private void ensureNotClaimed(Long userId, Long taskId) {
        if (recordRepository.existsByUserIdAndShareTaskId(userId, taskId)) {
            throw new BusinessException("SHARE_TASK_ALREADY_CLAIMED", "分享任务已领取");
        }
    }

    /**
     * 校验分享任务每日领取上限。任务行锁已持有，因此并发领取同一任务不会突破配置库存。
     */
    private void ensureTaskDailyLimit(ShareTask task) {
        if (task.getDailyClaimLimit() == null || task.getDailyClaimLimit() <= 0) {
            return;
        }
        var claimedToday = recordRepository.countByShareTaskIdAndCreatedAtGreaterThanEqual(task.getId(), startOfToday());
        if (claimedToday >= task.getDailyClaimLimit()) {
            throw new BusinessException("SHARE_TASK_DAILY_LIMIT_REACHED", "该分享任务今日额度已用完");
        }
    }

    /**
     * 校验记录归属，防止用户提交或篡改他人的分享任务记录。
     */
    private void ensureRecordOwner(ShareTaskRecord record, Long userId) {
        if (!record.getUserId().equals(userId)) {
            throw new BusinessException("SHARE_TASK_RECORD_FORBIDDEN", "不能操作他人的分享任务记录");
        }
    }

    /**
     * 计算当天开始时间，分享任务每日额度按服务器时区自然日统计。
     */
    private Instant startOfToday() {
        var zoneId = ZoneId.systemDefault();
        return LocalDate.now(zoneId).atStartOfDay(zoneId).toInstant();
    }

    /**
     * 按任务 ID 批量读取分享任务配置，用于记录列表补齐任务标题。
     */
    private Map<Long, ShareTask> tasksById(List<Long> taskIds) {
        if (taskIds == null || taskIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return shareTaskRepository.findAllById(taskIds).stream()
                .collect(Collectors.toMap(ShareTask::getId, Function.identity(), (left, ignored) -> left));
    }

    /**
     * 按用户 ID 批量读取账号映射，后台审核列表需要展示账号但记录只保存稳定用户 ID。
     */
    private Map<Long, String> accountMap(List<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return userRepository.findAllById(userIds).stream()
                .collect(Collectors.toMap(User::getId, User::getAccount, (left, ignored) -> left));
    }

    /**
     * 将分享任务配置列表转换为响应模型，并合并当前用户的领取审核状态。
     */
    private List<ShareTaskResponse> toTaskResponses(List<ShareTask> tasks, Long userId) {
        var recordsByTaskId = recordsByTaskId(userId);
        return tasks.stream().map(task -> toTaskResponse(task, recordsByTaskId.get(task.getId()))).toList();
    }

    /**
     * 将当前用户分享任务记录按任务 ID 聚合，方便前台任务列表展示状态。
     */
    private Map<Long, ShareTaskRecord> recordsByTaskId(Long userId) {
        if (userId == null) {
            return Collections.emptyMap();
        }
        return recordRepository.findByUserIdOrderByIdDesc(userId).stream()
                .collect(Collectors.toMap(ShareTaskRecord::getShareTaskId, Function.identity(), (first, ignored) -> first));
    }

    /**
     * 转换分享任务响应，任务配置和用户领取状态共用同一输出结构。
     */
    private ShareTaskResponse toTaskResponse(ShareTask task, ShareTaskRecord record) {
        return new ShareTaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getReward(),
                task.getRequiredVipLevel(),
                task.getDailyClaimLimit(),
                task.getProofRequirement(),
                task.getStatus(),
                record == null ? null : record.getId(),
                record == null ? null : record.getStatus(),
                task.getCreatedAt(),
                task.getUpdatedAt()
        );
    }

    /**
     * 转换分享任务记录响应，账号或任务缺失时保留 ID，避免历史记录无法展示。
     */
    private ShareTaskRecordResponse toRecordResponse(ShareTaskRecord record, Map<Long, ShareTask> taskMap, Map<Long, String> accountMap) {
        var task = taskMap.get(record.getShareTaskId());
        return new ShareTaskRecordResponse(
                record.getId(),
                record.getUserId(),
                accountMap.get(record.getUserId()),
                record.getShareTaskId(),
                task == null ? "分享任务 #" + record.getShareTaskId() : task.getTitle(),
                record.getStatus(),
                record.getReward(),
                record.getProofText(),
                record.getProofImageUrl(),
                record.getBizNo(),
                record.getReviewRemark(),
                record.getReviewedBy(),
                record.getSubmittedAt(),
                record.getReviewedAt(),
                record.getCreatedAt(),
                record.getUpdatedAt()
        );
    }

    /**
     * 统一校验并规整奖励金额，避免零金额或负金额进入审核入账链路。
     */
    private BigDecimal normalizeAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("INVALID_SHARE_TASK_REWARD", "分享任务奖励必须大于 0");
        }
        return amount.stripTrailingZeros();
    }

    /**
     * 生成分享任务奖励业务号，钱包流水通过该业务号防止重复入账。
     */
    private String nextBizNo(Long userId) {
        return "ST" + userId + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    }

    /**
     * 清理可选文本字段，空白内容统一按空值处理。
     */
    private String cleanOptional(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    /**
     * 判断文本是否为空白，用于提交凭证时要求至少提供一种证明材料。
     */
    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}