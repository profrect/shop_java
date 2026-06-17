package com.taskmall.taskcenter;

import com.taskmall.common.BusinessException;
import com.taskmall.taskcenter.dto.AssignTaskPlanRequest;
import com.taskmall.taskcenter.dto.ReviewTaskCenterRecordRequest;
import com.taskmall.taskcenter.dto.SaveTaskCenterItemRequest;
import com.taskmall.taskcenter.dto.SaveTaskPlanRequest;
import com.taskmall.taskcenter.dto.SaveTaskProductRequest;
import com.taskmall.taskcenter.dto.SubmitTaskCenterRecordRequest;
import com.taskmall.taskcenter.dto.TaskCenterItemResponse;
import com.taskmall.taskcenter.dto.TaskCenterRecordResponse;
import com.taskmall.taskcenter.dto.TaskPlanRecordResponse;
import com.taskmall.taskcenter.dto.TaskPlanResponse;
import com.taskmall.taskcenter.dto.TaskProductResponse;
import com.taskmall.user.User;
import com.taskmall.user.UserRepository;
import com.taskmall.user.UserStatus;
import com.taskmall.vip.VipLevelRepository;
import com.taskmall.wallet.WalletService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 任务中心业务服务，统一承载商品配置、任务领取、提交审核、奖励入账和计划自动拉入。
 */
@Service
public class TaskCenterService {

    private final TaskProductRepository productRepository;
    private final TaskCenterItemRepository itemRepository;
    private final TaskCenterRecordRepository recordRepository;
    private final TaskPlanRepository planRepository;
    private final TaskPlanItemRepository planItemRepository;
    private final TaskPlanRecordRepository planRecordRepository;
    private final UserRepository userRepository;
    private final VipLevelRepository vipLevelRepository;
    private final WalletService walletService;

    /**
     * 注入任务中心所需仓储和钱包服务，奖励入账始终通过钱包统一资金链路完成。
     */
    public TaskCenterService(
            TaskProductRepository productRepository,
            TaskCenterItemRepository itemRepository,
            TaskCenterRecordRepository recordRepository,
            TaskPlanRepository planRepository,
            TaskPlanItemRepository planItemRepository,
            TaskPlanRecordRepository planRecordRepository,
            UserRepository userRepository,
            VipLevelRepository vipLevelRepository,
            WalletService walletService
    ) {
        this.productRepository = productRepository;
        this.itemRepository = itemRepository;
        this.recordRepository = recordRepository;
        this.planRepository = planRepository;
        this.planItemRepository = planItemRepository;
        this.planRecordRepository = planRecordRepository;
        this.userRepository = userRepository;
        this.vipLevelRepository = vipLevelRepository;
        this.walletService = walletService;
    }

    /**
     * 查询前台启用商品，商品只用于展示和任务关联，不触发任何资金动作。
     */
    @Transactional(readOnly = true)
    public List<TaskProductResponse> visibleProducts() {
        return productRepository.findByEnabledTrueOrderBySortOrderAscIdDesc().stream()
                .map(this::toProductResponse)
                .toList();
    }

    /**
     * 查询后台全部商品，包含停用商品，方便运营恢复历史配置。
     */
    @Transactional(readOnly = true)
    public List<TaskProductResponse> adminProducts() {
        return productRepository.findAllByOrderBySortOrderAscIdDesc().stream()
                .map(this::toProductResponse)
                .toList();
    }

    /**
     * 后台创建任务商品，商品价格只作为展示字段，不进入钱包扣款或统计。
     */
    @Transactional
    public TaskProductResponse createProduct(SaveTaskProductRequest request) {
        var product = new TaskProduct();
        fillProduct(product, request);
        return toProductResponse(productRepository.save(product));
    }

    /**
     * 后台更新任务商品。商品更新只影响后续展示，已领取任务记录继续保留任务快照。
     */
    @Transactional
    public TaskProductResponse updateProduct(Long productId, SaveTaskProductRequest request) {
        var product = productRepository.findLockedById(productId)
                .orElseThrow(() -> new BusinessException("TASK_PRODUCT_NOT_FOUND", "任务商品不存在"));
        fillProduct(product, request);
        return toProductResponse(productRepository.save(product));
    }

    /**
     * 查询前台任务中心列表，登录用户会合并自己的领取和审核状态。
     */
    @Transactional(readOnly = true)
    public List<TaskCenterItemResponse> visibleItems(Long userId) {
        return toItemResponses(itemRepository.findByStatusOrderBySortOrderAscIdDesc(TaskCenterItemStatus.ENABLED), userId);
    }

    /**
     * 查询后台任务中心配置，包含启用和停用任务。
     */
    @Transactional(readOnly = true)
    public List<TaskCenterItemResponse> adminItems() {
        return toItemResponses(itemRepository.findAllByOrderBySortOrderAscIdDesc(), null);
    }

    /**
     * 后台创建任务中心任务，任务可关联商品，也可作为纯视频或 VA 任务存在。
     */
    @Transactional
    public TaskCenterItemResponse createItem(SaveTaskCenterItemRequest request) {
        var item = new TaskCenterItem();
        fillItem(item, request);
        return toItemResponse(itemRepository.save(item), productsById(nullableIds(item.getProductId())), null);
    }

    /**
     * 后台更新任务中心任务。配置只影响后续领取，已领取记录继续按领取时奖励快照审核入账。
     */
    @Transactional
    public TaskCenterItemResponse updateItem(Long itemId, SaveTaskCenterItemRequest request) {
        var item = itemRepository.findLockedById(itemId)
                .orElseThrow(() -> new BusinessException("TASK_CENTER_ITEM_NOT_FOUND", "任务中心任务不存在"));
        fillItem(item, request);
        return toItemResponse(itemRepository.save(item), productsById(nullableIds(item.getProductId())), null);
    }

    /**
     * 用户领取任务中心任务。任务行、用户行和钱包行按固定顺序锁定，防止并发突破门槛或重复领取。
     */
    @Transactional
    public TaskCenterRecordResponse claimItem(Long userId, Long itemId) {
        var item = itemRepository.findLockedById(itemId)
                .orElseThrow(() -> new BusinessException("TASK_CENTER_ITEM_NOT_FOUND", "任务中心任务不存在"));
        if (item.getStatus() != TaskCenterItemStatus.ENABLED) {
            throw new BusinessException("TASK_CENTER_ITEM_DISABLED", "任务中心任务已下架");
        }

        var user = lockActiveUser(userId);
        ensureTaskEnabled(user);
        ensureVipEligible(user, item.getRequiredVipLevel());
        ensureNotClaimed(userId, item.getId(), true);
        ensureItemDailyLimit(item);
        ensureBalanceEligible(userId, item);

        var record = new TaskCenterRecord();
        record.setUserId(userId);
        record.setTaskItemId(item.getId());
        record.setReward(calculateClaimReward(user, item));
        record.setBizNo(nextBizNo(userId));
        record.setStatus(TaskCenterRecordStatus.CLAIMED);
        var saved = recordRepository.save(record);
        return toRecordResponse(saved, itemsById(List.of(item.getId())), productsById(nullableIds(item.getProductId())), Collections.emptyMap(), accountMap(List.of(userId)));
    }

    /**
     * 用户提交任务中心凭证。提交只进入待审核状态，不改变余额，奖励必须等待后台审核通过。
     */
    @Transactional
    public TaskCenterRecordResponse submitRecord(Long userId, Long recordId, SubmitTaskCenterRecordRequest request) {
        var record = recordRepository.findLockedById(recordId)
                .orElseThrow(() -> new BusinessException("TASK_CENTER_RECORD_NOT_FOUND", "任务中心记录不存在"));
        ensureRecordOwner(record, userId);
        if (record.getStatus() != TaskCenterRecordStatus.CLAIMED && record.getStatus() != TaskCenterRecordStatus.REJECTED) {
            throw new BusinessException("TASK_CENTER_RECORD_NOT_SUBMITTABLE", "当前状态不能提交任务凭证");
        }

        var item = itemRepository.findById(record.getTaskItemId())
                .orElseThrow(() -> new BusinessException("TASK_CENTER_ITEM_NOT_FOUND", "任务中心任务不存在"));
        if (Boolean.TRUE.equals(item.getProofRequired()) && isBlank(request.proofText()) && isBlank(request.proofImageUrl()) && isBlank(request.note())) {
            throw new BusinessException("TASK_CENTER_PROOF_REQUIRED", "请提交任务凭证");
        }

        record.setProofText(cleanOptional(request.proofText()));
        record.setProofImageUrl(cleanOptional(request.proofImageUrl()));
        record.setSubmitNote(cleanOptional(request.note()));
        record.setStatus(TaskCenterRecordStatus.SUBMITTED);
        record.setReviewRemark(null);
        record.setReviewedBy(null);
        record.setReviewedAt(null);
        record.setSubmittedAt(Instant.now());

        var saved = recordRepository.save(record);
        return toRecordResponse(saved, itemsById(List.of(saved.getTaskItemId())), productsByItemIds(List.of(saved.getTaskItemId())), plansById(nullableIds(saved.getPlanId())), accountMap(List.of(userId)));
    }

    /**
     * 查询当前用户任务中心记录，用于前台展示领取、提交、审核和到账结果。
     */
    @Transactional(readOnly = true)
    public List<TaskCenterRecordResponse> myRecords(Long userId) {
        var records = recordRepository.findByUserIdOrderByIdDesc(userId);
        return toRecordResponses(records);
    }

    /**
     * 后台查询全部任务中心记录，用于审核用户提交的商品、视频和 VA 任务凭证。
     */
    @Transactional(readOnly = true)
    public List<TaskCenterRecordResponse> adminRecords() {
        return toRecordResponses(recordRepository.findAllByOrderByIdDesc());
    }

    /**
     * 后台审核通过任务中心记录。状态变更、奖励入账和计划进度推进在同一事务内完成。
     */
    @Transactional
    public TaskCenterRecordResponse approveRecord(Long adminId, Long recordId, ReviewTaskCenterRecordRequest request) {
        var record = recordRepository.findLockedById(recordId)
                .orElseThrow(() -> new BusinessException("TASK_CENTER_RECORD_NOT_FOUND", "任务中心记录不存在"));
        if (record.getStatus() != TaskCenterRecordStatus.SUBMITTED) {
            throw new BusinessException("TASK_CENTER_RECORD_REVIEWED", "任务中心记录不能重复审核");
        }

        record.setStatus(TaskCenterRecordStatus.APPROVED);
        record.setReviewRemark(cleanOptional(request.remark()));
        record.setReviewedBy(adminId);
        record.setReviewedAt(Instant.now());

        // 任务中心奖励属于审核后发放类资金变动，必须使用记录业务号走钱包流水幂等入账。
        walletService.creditTaskCenterReward(record.getUserId(), record.getBizNo(), record.getReward());
        var saved = recordRepository.save(record);
        refreshPlanProgress(saved);
        return toRecordResponses(List.of(saved)).getFirst();
    }

    /**
     * 后台驳回任务中心记录。驳回只改变审核状态和备注，不触发任何钱包余额变动。
     */
    @Transactional
    public TaskCenterRecordResponse rejectRecord(Long adminId, Long recordId, ReviewTaskCenterRecordRequest request) {
        var record = recordRepository.findLockedById(recordId)
                .orElseThrow(() -> new BusinessException("TASK_CENTER_RECORD_NOT_FOUND", "任务中心记录不存在"));
        if (record.getStatus() != TaskCenterRecordStatus.SUBMITTED) {
            throw new BusinessException("TASK_CENTER_RECORD_REVIEWED", "任务中心记录不能重复审核");
        }

        record.setStatus(TaskCenterRecordStatus.REJECTED);
        record.setReviewRemark(cleanOptional(request.remark()));
        record.setReviewedBy(adminId);
        record.setReviewedAt(Instant.now());
        return toRecordResponses(List.of(recordRepository.save(record))).getFirst();
    }

    /**
     * 查询前台启用任务计划，登录用户会合并自己的计划参与状态。
     */
    @Transactional(readOnly = true)
    public List<TaskPlanResponse> visiblePlans(Long userId) {
        return toPlanResponses(planRepository.findByStatusOrderBySortOrderAscIdDesc(TaskPlanStatus.ENABLED), userId);
    }

    /**
     * 查询后台全部任务计划，包含停用计划和自动拉入开关状态。
     */
    @Transactional(readOnly = true)
    public List<TaskPlanResponse> adminPlans() {
        return toPlanResponses(planRepository.findAllByOrderBySortOrderAscIdDesc(), null);
    }

    /**
     * 后台创建任务计划。计划只组合任务和拉入规则，不直接改变用户余额。
     */
    @Transactional
    public TaskPlanResponse createPlan(SaveTaskPlanRequest request) {
        var plan = new TaskPlan();
        fillPlan(plan, request);
        var saved = planRepository.save(plan);
        replacePlanItems(saved.getId(), request.taskItemIds());
        return toPlanResponses(List.of(saved), null).getFirst();
    }

    /**
     * 后台更新任务计划。任务组合整体替换，只影响后续拉入，不回改已有计划记录。
     */
    @Transactional
    public TaskPlanResponse updatePlan(Long planId, SaveTaskPlanRequest request) {
        var plan = planRepository.findLockedById(planId)
                .orElseThrow(() -> new BusinessException("TASK_PLAN_NOT_FOUND", "任务计划不存在"));
        fillPlan(plan, request);
        var saved = planRepository.save(plan);
        replacePlanItems(saved.getId(), request.taskItemIds());
        return toPlanResponses(List.of(saved), null).getFirst();
    }

    /**
     * 后台人工把用户拉入任务计划。拉入只生成计划记录和任务领取记录，不直接发放奖励。
     */
    @Transactional
    public TaskPlanRecordResponse assignPlan(Long planId, AssignTaskPlanRequest request) {
        var user = lockActiveUser(request.userId());
        ensureTaskEnabled(user);
        var plan = lockEnabledPlan(planId);
        var planRecord = assignPlanToUser(user, plan, TaskPlanRecordSource.MANUAL, true);
        return toPlanRecordResponses(List.of(planRecord)).getFirst();
    }

    /**
     * 当前用户触发自动拉入计划。系统只生成计划记录和任务记录，资金仍等待任务审核通过后发放。
     */
    @Transactional
    public List<TaskPlanRecordResponse> autoAssignPlans(Long userId) {
        var user = lockActiveUser(userId);
        ensureTaskEnabled(user);
        var assigned = new ArrayList<TaskPlanRecord>();
        var plans = planRepository.findByAutoAssignEnabledTrueAndStatusOrderBySortOrderAscIdDesc(TaskPlanStatus.ENABLED);
        for (var candidate : plans) {
            var plan = planRepository.findLockedById(candidate.getId()).orElse(null);
            if (plan == null || plan.getStatus() != TaskPlanStatus.ENABLED || !Boolean.TRUE.equals(plan.getAutoAssignEnabled())) {
                continue;
            }
            var record = assignPlanToUser(user, plan, TaskPlanRecordSource.AUTO, false);
            if (record != null) {
                assigned.add(record);
            }
        }
        return toPlanRecordResponses(assigned);
    }

    /**
     * 查询当前用户任务计划记录，用于前台展示自动拉入和人工分配结果。
     */
    @Transactional(readOnly = true)
    public List<TaskPlanRecordResponse> myPlanRecords(Long userId) {
        return toPlanRecordResponses(planRecordRepository.findByUserIdOrderByIdDesc(userId));
    }

    /**
     * 后台查询全部任务计划记录，用于审计计划来源、进度和完成情况。
     */
    @Transactional(readOnly = true)
    public List<TaskPlanRecordResponse> adminPlanRecords() {
        return toPlanRecordResponses(planRecordRepository.findAllByOrderByIdDesc());
    }

    /**
     * 将后台商品请求写入实体，统一清理文本并规范化展示价格。
     */
    private void fillProduct(TaskProduct product, SaveTaskProductRequest request) {
        product.setName(request.name().trim());
        product.setDescription(cleanOptional(request.description()));
        product.setImageUrl(cleanOptional(request.imageUrl()));
        product.setPrice(normalizeNonNegativeAmount(request.price(), "INVALID_TASK_PRODUCT_PRICE", "商品价格不能小于 0"));
        product.setInvestmentDays(request.investmentDays());
        product.setDailyYieldRate(normalizeNonNegativeAmount(request.dailyYieldRate(), "INVALID_INVESTMENT_RATE", "投资收益率不能小于 0"));
        product.setYieldType(normalizeChoice(request.yieldType(), List.of("FIXED", "DAILY_RATE", "TOTAL_RATE"), "INVALID_YIELD_TYPE", "投资收益展示类型无效"));
        product.setSalesStatus(normalizeChoice(request.salesStatus(), List.of("ON_SALE", "SOLD_OUT", "COMING_SOON"), "INVALID_SALES_STATUS", "销售状态无效"));
        product.setDividendType(normalizeChoice(request.dividendType(), List.of("AFTER_REVIEW", "DAILY", "MATURITY"), "INVALID_DIVIDEND_TYPE", "派息展示类型无效"));
        product.setDividendTime(cleanOptional(request.dividendTime()));
        product.setImmediateDividend(request.immediateDividend());
        product.setBonusAmount(normalizeNonNegativeAmount(request.bonusAmount(), "INVALID_BONUS_AMOUNT", "赠送金额不能小于 0"));
        product.setMaxInvestAmount(normalizeNonNegativeAmount(request.maxInvestAmount(), "INVALID_MAX_INVEST_AMOUNT", "最大投资金额不能小于 0"));
        product.setPurchasedProgress(Math.min(100, request.purchasedProgress()));
        product.setOriginalPrice(normalizeNonNegativeAmount(request.originalPrice(), "INVALID_ORIGINAL_PRICE", "原价不能小于 0"));
        product.setProductType(normalizeChoice(request.productType(), List.of("INVESTMENT", "TASK", "PROMOTION"), "INVALID_PRODUCT_TYPE", "产品类型无效"));
        product.setInvestmentNote(cleanOptional(request.investmentNote()));
        product.setSortOrder(request.sortOrder());
        product.setEnabled(request.enabled());
    }

    /**
     * 将后台任务请求写入实体，并校验关联商品存在，避免任务指向无效商品。
     */
    private void fillItem(TaskCenterItem item, SaveTaskCenterItemRequest request) {
        if (request.productId() != null && !productRepository.existsById(request.productId())) {
            throw new BusinessException("TASK_PRODUCT_NOT_FOUND", "任务商品不存在");
        }
        item.setProductId(request.productId());
        item.setTitle(request.title().trim());
        item.setDescription(cleanOptional(request.description()));
        item.setTaskType(request.taskType());
        item.setReward(normalizeAmount(request.reward(), "INVALID_TASK_CENTER_REWARD", "任务奖励必须大于 0"));
        item.setRewardMode(request.rewardMode());
        item.setRequiredVipLevel(request.requiredVipLevel());
        item.setDailyClaimLimit(request.dailyClaimLimit());
        item.setMinAvailableBalance(normalizeNonNegativeAmount(request.minAvailableBalance(), "INVALID_TASK_CENTER_BALANCE", "最低余额不能小于 0"));
        item.setProofRequired(request.proofRequired());
        item.setProofRequirement(cleanOptional(request.proofRequirement()));
        item.setStatus(request.status());
        item.setSortOrder(request.sortOrder());
    }

    /**
     * 将后台计划请求写入实体，计划配置只影响拉入规则和任务组合。
     */
    private void fillPlan(TaskPlan plan, SaveTaskPlanRequest request) {
        plan.setName(request.name().trim());
        plan.setDescription(cleanOptional(request.description()));
        plan.setRequiredVipLevel(request.requiredVipLevel());
        plan.setMaxMembers(request.maxMembers());
        plan.setAutoAssignEnabled(request.autoAssignEnabled());
        plan.setStatus(request.status());
        plan.setSortOrder(request.sortOrder());
    }

    /**
     * 整体替换计划任务组合，避免旧任务明细在运营调整后继续残留。
     */
    private void replacePlanItems(Long planId, List<Long> rawTaskItemIds) {
        var taskItemIds = normalizeIds(rawTaskItemIds);
        var itemMap = itemsById(taskItemIds);
        if (itemMap.size() != taskItemIds.size()) {
            throw new BusinessException("TASK_CENTER_ITEM_NOT_FOUND", "计划包含不存在的任务中心任务");
        }

        planItemRepository.deleteByPlanId(planId);
        var planItems = new ArrayList<TaskPlanItem>();
        for (var index = 0; index < taskItemIds.size(); index++) {
            var planItem = new TaskPlanItem();
            planItem.setPlanId(planId);
            planItem.setTaskItemId(taskItemIds.get(index));
            planItem.setSortOrder((index + 1) * 10);
            planItems.add(planItem);
        }
        planItemRepository.saveAll(planItems);
    }

    /**
     * 自动或人工把用户拉入计划。用户行和计划行已持有锁，唯一键兜底防止重复计划记录。
     */
    private TaskPlanRecord assignPlanToUser(User user, TaskPlan plan, TaskPlanRecordSource source, boolean strict) {
        if (user.getVipLevel() < plan.getRequiredVipLevel()) {
            return rejectOrSkip(strict, "TASK_PLAN_VIP_REQUIRED", "用户 VIP 等级不足，不能拉入该计划");
        }
        if (planRecordRepository.existsByUserIdAndPlanId(user.getId(), plan.getId())) {
            return rejectOrSkip(strict, "TASK_PLAN_ALREADY_ASSIGNED", "用户已在该任务计划中");
        }
        if (plan.getMaxMembers() != null && plan.getMaxMembers() > 0 && planRecordRepository.countByPlanId(plan.getId()) >= plan.getMaxMembers()) {
            return rejectOrSkip(strict, "TASK_PLAN_MEMBER_LIMIT_REACHED", "任务计划名额已满");
        }

        var planItems = planItemRepository.findByPlanIdOrderBySortOrderAscIdAsc(plan.getId());
        if (planItems.isEmpty()) {
            return rejectOrSkip(strict, "TASK_PLAN_EMPTY", "任务计划未配置任务");
        }
        var taskItemIds = planItems.stream().map(TaskPlanItem::getTaskItemId).toList();
        var itemMap = itemsById(taskItemIds);
        if (itemMap.size() != taskItemIds.size()) {
            return rejectOrSkip(strict, "TASK_PLAN_ITEM_INVALID", "任务计划包含无效任务");
        }
        for (var taskItemId : taskItemIds) {
            var item = itemMap.get(taskItemId);
            if (item.getStatus() != TaskCenterItemStatus.ENABLED) {
                return rejectOrSkip(strict, "TASK_PLAN_ITEM_DISABLED", "任务计划包含已停用任务");
            }
            if (recordRepository.existsByUserIdAndTaskItemId(user.getId(), taskItemId)) {
                return rejectOrSkip(strict, "TASK_PLAN_ITEM_ALREADY_CLAIMED", "用户已领取计划内任务");
            }
        }

        var planRecord = new TaskPlanRecord();
        planRecord.setUserId(user.getId());
        planRecord.setPlanId(plan.getId());
        planRecord.setSource(source);
        planRecord.setStatus(TaskPlanRecordStatus.ACTIVE);
        planRecord.setCurrentStep(0);
        planRecord.setTotalSteps(taskItemIds.size());
        var savedPlanRecord = planRecordRepository.save(planRecord);

        var taskRecords = new ArrayList<TaskCenterRecord>();
        for (var taskItemId : taskItemIds) {
            var item = itemMap.get(taskItemId);
            var record = new TaskCenterRecord();
            record.setUserId(user.getId());
            record.setTaskItemId(item.getId());
            record.setPlanId(plan.getId());
            record.setPlanRecordId(savedPlanRecord.getId());
            record.setReward(calculateClaimReward(user, item));
            record.setBizNo(nextBizNo(user.getId()));
            record.setStatus(TaskCenterRecordStatus.CLAIMED);
            taskRecords.add(record);
        }
        recordRepository.saveAll(taskRecords);
        return savedPlanRecord;
    }

    /**
     * 自动拉入遇到不满足条件时静默跳过，人工分配则返回明确业务错误。
     */
    private TaskPlanRecord rejectOrSkip(boolean strict, String code, String message) {
        if (strict) {
            throw new BusinessException(code, message);
        }
        return null;
    }

    /**
     * 任务审核通过后刷新计划进度，只有计划内任务全部通过才把计划记录切到完成。
     */
    private void refreshPlanProgress(TaskCenterRecord record) {
        if (record.getPlanRecordId() == null) {
            return;
        }
        var planRecord = planRecordRepository.findLockedById(record.getPlanRecordId())
                .orElseThrow(() -> new BusinessException("TASK_PLAN_RECORD_NOT_FOUND", "任务计划记录不存在"));
        var approvedCount = Math.toIntExact(recordRepository.countByPlanRecordIdAndStatus(planRecord.getId(), TaskCenterRecordStatus.APPROVED));
        planRecord.setCurrentStep(Math.min(approvedCount, planRecord.getTotalSteps()));
        if (planRecord.getCurrentStep() >= planRecord.getTotalSteps() && planRecord.getStatus() == TaskPlanRecordStatus.ACTIVE) {
            planRecord.setStatus(TaskPlanRecordStatus.COMPLETED);
            planRecord.setCompletedAt(Instant.now());
        }
        planRecordRepository.save(planRecord);
    }

    /**
     * 锁定并校验用户可用状态，避免禁用用户继续领取任务或被拉入计划。
     */
    private User lockActiveUser(Long userId) {
        var user = userRepository.findLockedById(userId)
                .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "用户不存在"));
        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new BusinessException("USER_DISABLED", "账号已被禁用");
        }
        return user;
    }

    /**
     * 锁定并校验计划处于启用状态，人工分配不能绕过后台停用状态。
     */
    private TaskPlan lockEnabledPlan(Long planId) {
        var plan = planRepository.findLockedById(planId)
                .orElseThrow(() -> new BusinessException("TASK_PLAN_NOT_FOUND", "任务计划不存在"));
        if (plan.getStatus() != TaskPlanStatus.ENABLED) {
            throw new BusinessException("TASK_PLAN_DISABLED", "任务计划已停用");
        }
        return plan;
    }

    /**
     * 校验会员是否允许任务中心领取或计划拉入。关闭后不影响已存在任务记录审核。
     */
    private void ensureTaskEnabled(User user) {
        if (!Boolean.TRUE.equals(user.getTaskEnabled())) {
            throw new BusinessException("TASK_DISABLED_BY_ADMIN", "该会员任务功能已被后台关闭");
        }
    }

    /**
     * 校验 VIP 等级门槛，任务领取和计划拉入都不能只依赖前端判断。
     */
    private void ensureVipEligible(User user, Integer requiredVipLevel) {
        if (user.getVipLevel() < requiredVipLevel) {
            throw new BusinessException("VIP_LEVEL_REQUIRED", "VIP 等级不足");
        }
    }

    /**
     * 校验用户没有领取过同一任务，避免重复审核后重复发放奖励。
     */
    private void ensureNotClaimed(Long userId, Long itemId, boolean strict) {
        if (recordRepository.existsByUserIdAndTaskItemId(userId, itemId)) {
            rejectOrSkip(strict, "TASK_CENTER_ALREADY_CLAIMED", "任务已领取");
        }
    }

    /**
     * 校验任务每日领取上限。任务行锁已持有，因此同一任务并发领取不会突破配置库存。
     */
    private void ensureItemDailyLimit(TaskCenterItem item) {
        if (item.getDailyClaimLimit() == null || item.getDailyClaimLimit() <= 0) {
            return;
        }
        var claimedToday = recordRepository.countByTaskItemIdAndCreatedAtGreaterThanEqual(item.getId(), startOfToday());
        if (claimedToday >= item.getDailyClaimLimit()) {
            throw new BusinessException("TASK_CENTER_DAILY_LIMIT_REACHED", "该任务今日额度已用完");
        }
    }

    /**
     * 校验最低余额门槛。这里只读取并锁定钱包可用余额，不冻结、不扣减用户资金。
     */
    private void ensureBalanceEligible(Long userId, TaskCenterItem item) {
        if (item.getMinAvailableBalance() == null || item.getMinAvailableBalance().compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        var availableBalance = walletService.lockedAvailableBalance(userId);
        if (availableBalance.compareTo(item.getMinAvailableBalance()) < 0) {
            throw new BusinessException("TASK_CENTER_BALANCE_REQUIRED", "可用余额未达到任务领取门槛");
        }
    }

    /**
     * 计算领取时最终奖励并快照到记录，后续 VIP 权益或任务配置变化不影响已领取记录。
     */
    private BigDecimal calculateClaimReward(User user, TaskCenterItem item) {
        var baseReward = item.getReward();
        if (item.getRewardMode() != TaskCenterRewardMode.VIP_BONUS) {
            return baseReward;
        }
        var vipRate = vipLevelRepository.findByLevelNoAndEnabledTrue(user.getVipLevel())
                .map(level -> level.getCommissionRate())
                .orElse(BigDecimal.ZERO);
        return baseReward.multiply(BigDecimal.ONE.add(vipRate)).setScale(8, RoundingMode.DOWN).stripTrailingZeros();
    }

    /**
     * 校验记录归属，防止用户提交或篡改他人的任务中心记录。
     */
    private void ensureRecordOwner(TaskCenterRecord record, Long userId) {
        if (!record.getUserId().equals(userId)) {
            throw new BusinessException("TASK_CENTER_RECORD_FORBIDDEN", "不能操作他人的任务中心记录");
        }
    }

    /**
     * 计算当天开始时间，每日额度按服务器时区自然日统计。
     */
    private Instant startOfToday() {
        var zoneId = ZoneId.systemDefault();
        return LocalDate.now(zoneId).atStartOfDay(zoneId).toInstant();
    }

    /**
     * 生成任务中心奖励业务号，钱包流水用它保证同一记录最多发放一次奖励。
     */
    private String nextBizNo(Long userId) {
        return "TC" + userId + UUID.randomUUID().toString().replace("-", "").substring(0, 22);
    }

    /**
     * 将商品实体转换为响应模型。
     */
    private TaskProductResponse toProductResponse(TaskProduct product) {
        return new TaskProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getImageUrl(),
                product.getPrice() == null ? BigDecimal.ZERO : product.getPrice(),
                product.getInvestmentDays() == null ? 1 : product.getInvestmentDays(),
                product.getDailyYieldRate() == null ? BigDecimal.ZERO : product.getDailyYieldRate(),
                product.getYieldType() == null ? "FIXED" : product.getYieldType(),
                product.getSalesStatus() == null ? "ON_SALE" : product.getSalesStatus(),
                product.getDividendType() == null ? "AFTER_REVIEW" : product.getDividendType(),
                product.getDividendTime(),
                Boolean.TRUE.equals(product.getImmediateDividend()),
                product.getBonusAmount() == null ? BigDecimal.ZERO : product.getBonusAmount(),
                product.getMaxInvestAmount() == null ? BigDecimal.ZERO : product.getMaxInvestAmount(),
                product.getPurchasedProgress() == null ? 0 : Math.min(100, Math.max(0, product.getPurchasedProgress())),
                product.getOriginalPrice() == null ? BigDecimal.ZERO : product.getOriginalPrice(),
                product.getProductType() == null ? "INVESTMENT" : product.getProductType(),
                product.getInvestmentNote(),
                product.getSortOrder(),
                product.getEnabled(),
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }

    /**
     * 将任务配置列表转换为响应模型，并合并当前用户领取状态。
     */
    private List<TaskCenterItemResponse> toItemResponses(List<TaskCenterItem> items, Long userId) {
        var productIds = items.stream().map(TaskCenterItem::getProductId).toList();
        var productMap = productsById(productIds);
        var recordsByItemId = recordsByItemId(userId);
        return items.stream()
                .map(item -> toItemResponse(item, productMap, recordsByItemId.get(item.getId())))
                .toList();
    }

    /**
     * 将任务配置转换为响应模型，并补充商品信息和用户记录状态。
     */
    private TaskCenterItemResponse toItemResponse(TaskCenterItem item, Map<Long, TaskProduct> productMap, TaskCenterRecord record) {
        var product = item.getProductId() == null ? null : productMap.get(item.getProductId());
        return new TaskCenterItemResponse(
                item.getId(),
                item.getProductId(),
                product == null ? null : product.getName(),
                product == null ? null : product.getImageUrl(),
                item.getTitle(),
                item.getDescription(),
                item.getTaskType(),
                item.getReward(),
                item.getRewardMode(),
                item.getRequiredVipLevel(),
                item.getDailyClaimLimit(),
                item.getMinAvailableBalance(),
                item.getProofRequired(),
                item.getProofRequirement(),
                item.getStatus(),
                item.getSortOrder(),
                record == null ? null : record.getId(),
                record == null ? null : record.getStatus(),
                item.getCreatedAt(),
                item.getUpdatedAt()
        );
    }

    /**
     * 将任务中心记录列表转换为响应模型，并批量补充任务、商品、计划和账号信息。
     */
    private List<TaskCenterRecordResponse> toRecordResponses(List<TaskCenterRecord> records) {
        var itemMap = itemsById(records.stream().map(TaskCenterRecord::getTaskItemId).toList());
        var productMap = productsById(itemMap.values().stream().map(TaskCenterItem::getProductId).toList());
        var planMap = plansById(records.stream().map(TaskCenterRecord::getPlanId).toList());
        var accounts = accountMap(records.stream().map(TaskCenterRecord::getUserId).toList());
        return records.stream()
                .map(record -> toRecordResponse(record, itemMap, productMap, planMap, accounts))
                .toList();
    }

    /**
     * 将单条任务中心记录转换为响应模型，缺失配置时保留记录本身可审计。
     */
    private TaskCenterRecordResponse toRecordResponse(
            TaskCenterRecord record,
            Map<Long, TaskCenterItem> itemMap,
            Map<Long, TaskProduct> productMap,
            Map<Long, TaskPlan> planMap,
            Map<Long, String> accounts
    ) {
        var item = itemMap.get(record.getTaskItemId());
        var product = item == null || item.getProductId() == null ? null : productMap.get(item.getProductId());
        var plan = record.getPlanId() == null ? null : planMap.get(record.getPlanId());
        return new TaskCenterRecordResponse(
                record.getId(),
                record.getUserId(),
                accounts.get(record.getUserId()),
                record.getTaskItemId(),
                item == null ? "任务配置已删除" : item.getTitle(),
                item == null ? null : item.getTaskType(),
                product == null ? null : product.getName(),
                record.getPlanId(),
                plan == null ? null : plan.getName(),
                record.getPlanRecordId(),
                record.getStatus(),
                record.getReward(),
                record.getBizNo(),
                record.getProofText(),
                record.getProofImageUrl(),
                record.getSubmitNote(),
                record.getReviewRemark(),
                record.getReviewedBy(),
                record.getSubmittedAt(),
                record.getReviewedAt(),
                record.getCreatedAt(),
                record.getUpdatedAt()
        );
    }

    /**
     * 将计划列表转换为响应模型，并合并当前用户计划参与状态。
     */
    private List<TaskPlanResponse> toPlanResponses(List<TaskPlan> plans, Long userId) {
        var planItems = planItemsByPlanId(plans.stream().map(TaskPlan::getId).toList());
        var itemIds = planItems.values().stream().flatMap(List::stream).map(TaskPlanItem::getTaskItemId).toList();
        var itemMap = itemsById(itemIds);
        var planRecordsByPlanId = planRecordsByPlanId(userId);
        return plans.stream()
                .map(plan -> toPlanResponse(plan, planItems.getOrDefault(plan.getId(), List.of()), itemMap, planRecordsByPlanId.get(plan.getId())))
                .toList();
    }

    /**
     * 将单条计划配置转换为响应模型，补齐计划内任务标题和用户参与状态。
     */
    private TaskPlanResponse toPlanResponse(
            TaskPlan plan,
            List<TaskPlanItem> planItems,
            Map<Long, TaskCenterItem> itemMap,
            TaskPlanRecord planRecord
    ) {
        var taskItemIds = planItems.stream().map(TaskPlanItem::getTaskItemId).toList();
        var taskItemTitles = taskItemIds.stream()
                .map(itemId -> itemMap.containsKey(itemId) ? itemMap.get(itemId).getTitle() : "任务配置已删除")
                .toList();
        return new TaskPlanResponse(
                plan.getId(),
                plan.getName(),
                plan.getDescription(),
                plan.getRequiredVipLevel(),
                plan.getMaxMembers(),
                plan.getAutoAssignEnabled(),
                plan.getStatus(),
                plan.getSortOrder(),
                taskItemIds,
                taskItemTitles,
                planRecord == null ? null : planRecord.getId(),
                planRecord == null ? null : planRecord.getStatus(),
                plan.getCreatedAt(),
                plan.getUpdatedAt()
        );
    }

    /**
     * 将计划记录列表转换为响应模型，并批量补齐计划名称和用户账号。
     */
    private List<TaskPlanRecordResponse> toPlanRecordResponses(List<TaskPlanRecord> records) {
        var planMap = plansById(records.stream().map(TaskPlanRecord::getPlanId).toList());
        var accounts = accountMap(records.stream().map(TaskPlanRecord::getUserId).toList());
        return records.stream()
                .map(record -> toPlanRecordResponse(record, planMap, accounts))
                .toList();
    }

    /**
     * 将单条计划记录转换为响应模型，计划缺失时仍保留记录可审计。
     */
    private TaskPlanRecordResponse toPlanRecordResponse(TaskPlanRecord record, Map<Long, TaskPlan> planMap, Map<Long, String> accounts) {
        var plan = planMap.get(record.getPlanId());
        return new TaskPlanRecordResponse(
                record.getId(),
                record.getUserId(),
                accounts.get(record.getUserId()),
                record.getPlanId(),
                plan == null ? "任务计划已删除" : plan.getName(),
                record.getStatus(),
                record.getSource(),
                record.getCurrentStep(),
                record.getTotalSteps(),
                record.getAssignedAt(),
                record.getCompletedAt(),
                record.getCreatedAt(),
                record.getUpdatedAt()
        );
    }

    /**
     * 查询当前用户记录并按任务 ID 聚合，任务大厅用它展示领取状态。
     */
    private Map<Long, TaskCenterRecord> recordsByItemId(Long userId) {
        if (userId == null) {
            return Collections.emptyMap();
        }
        return recordRepository.findByUserIdOrderByIdDesc(userId).stream()
                .collect(Collectors.toMap(TaskCenterRecord::getTaskItemId, Function.identity(), (first, ignored) -> first));
    }

    /**
     * 查询当前用户计划记录并按计划 ID 聚合，计划列表用它展示参与状态。
     */
    private Map<Long, TaskPlanRecord> planRecordsByPlanId(Long userId) {
        if (userId == null) {
            return Collections.emptyMap();
        }
        return planRecordRepository.findByUserIdOrderByIdDesc(userId).stream()
                .collect(Collectors.toMap(TaskPlanRecord::getPlanId, Function.identity(), (first, ignored) -> first));
    }

    /**
     * 批量读取商品并按 ID 聚合，空 ID 会被过滤掉。
     */
    private Map<Long, TaskProduct> productsById(List<Long> productIds) {
        var ids = normalizeIds(productIds);
        if (ids.isEmpty()) {
            return Collections.emptyMap();
        }
        return productRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(TaskProduct::getId, Function.identity()));
    }

    /**
     * 根据任务 ID 批量补齐商品信息，记录响应使用它减少重复查询。
     */
    private Map<Long, TaskProduct> productsByItemIds(List<Long> itemIds) {
        var itemMap = itemsById(itemIds);
        return productsById(itemMap.values().stream().map(TaskCenterItem::getProductId).toList());
    }

    /**
     * 批量读取任务配置并按 ID 聚合，记录和计划响应共用该映射。
     */
    private Map<Long, TaskCenterItem> itemsById(List<Long> itemIds) {
        var ids = normalizeIds(itemIds);
        if (ids.isEmpty()) {
            return Collections.emptyMap();
        }
        return itemRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(TaskCenterItem::getId, Function.identity()));
    }

    /**
     * 批量读取计划配置并按 ID 聚合，记录响应用它补齐计划名称。
     */
    private Map<Long, TaskPlan> plansById(List<Long> planIds) {
        var ids = normalizeIds(planIds);
        if (ids.isEmpty()) {
            return Collections.emptyMap();
        }
        return planRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(TaskPlan::getId, Function.identity()));
    }

    /**
     * 批量读取计划明细并按计划 ID 聚合，计划响应用它展示任务组合。
     */
    private Map<Long, List<TaskPlanItem>> planItemsByPlanId(List<Long> planIds) {
        var result = new HashMap<Long, List<TaskPlanItem>>();
        for (var planId : normalizeIds(planIds)) {
            result.put(planId, planItemRepository.findByPlanIdOrderBySortOrderAscIdAsc(planId));
        }
        return result;
    }

    /**
     * 批量读取用户账号并按用户 ID 聚合，后台审核列表用它展示会员账号。
     */
    private Map<Long, String> accountMap(List<Long> userIds) {
        var ids = normalizeIds(userIds);
        if (ids.isEmpty()) {
            return Collections.emptyMap();
        }
        return userRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(User::getId, User::getAccount));
    }

    /**
     * 清理 ID 列表，过滤空值并去重，避免批量查询带入无效条件。
     */
    private List<Long> normalizeIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        var seen = new HashSet<Long>();
        return ids.stream()
                .filter(id -> id != null && seen.add(id))
                .toList();
    }

    /**
     * 将可空 ID 包装成列表，避免 List.of(null) 在无商品或无计划关联时抛出空指针。
     */
    private List<Long> nullableIds(Long id) {
        return id == null ? List.of() : List.of(id);
    }

    /**
     * 判断文本是否为空，提交凭证校验用它统一处理 null 和空白字符串。
     */
    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    /**
     * 清理可选文本字段，避免空字符串和 null 在数据库里混用。
     */
    private String cleanOptional(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private String normalizeChoice(String value, List<String> allowedValues, String code, String message) {
        if (value == null || value.isBlank()) {
            throw new BusinessException(code, message);
        }
        var normalized = value.trim().toUpperCase();
        if (!allowedValues.contains(normalized)) {
            throw new BusinessException(code, message);
        }
        return normalized;
    }

    /**
     * 统一校验正向金额，防止零金额或负金额进入奖励结算链路。
     */
    private BigDecimal normalizeAmount(BigDecimal amount, String code, String message) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(code, message);
        }
        return amount.stripTrailingZeros();
    }

    /**
     * 统一校验非负金额，商品价格和余额门槛允许 0 表示不收费或不限制。
     */
    private BigDecimal normalizeNonNegativeAmount(BigDecimal amount, String code, String message) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException(code, message);
        }
        return amount.stripTrailingZeros();
    }
}