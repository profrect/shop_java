package com.taskmall.notification;

import com.taskmall.common.BusinessException;
import com.taskmall.notification.dto.AdminNotificationOverviewResponse;
import com.taskmall.notification.dto.NotificationOverviewResponse;
import com.taskmall.notification.dto.NotificationPopupResponse;
import com.taskmall.notification.dto.SaveNotificationPopupRequest;
import com.taskmall.notification.dto.SendStationMessageRequest;
import com.taskmall.notification.dto.StationMessageResponse;
import com.taskmall.user.User;
import com.taskmall.user.UserRepository;
import com.taskmall.wallet.RechargeOrderRepository;
import com.taskmall.wallet.WalletOrderStatus;
import com.taskmall.wallet.WithdrawOrderRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 通知业务服务，负责公告弹窗、站内信和后台待审订单提醒的统一编排。
 */
@Service
public class NotificationService {

    private final NotificationPopupRepository popupRepository;
    private final StationMessageRepository messageRepository;
    private final StationMessageReadRepository readRepository;
    private final UserRepository userRepository;
    private final RechargeOrderRepository rechargeOrderRepository;
    private final WithdrawOrderRepository withdrawOrderRepository;

    /**
     * 注入弹窗、站内信、已读记录、用户和订单仓储，通知状态和订单提醒保持分层读取。
     */
    public NotificationService(
            NotificationPopupRepository popupRepository,
            StationMessageRepository messageRepository,
            StationMessageReadRepository readRepository,
            UserRepository userRepository,
            RechargeOrderRepository rechargeOrderRepository,
            WithdrawOrderRepository withdrawOrderRepository
    ) {
        this.popupRepository = popupRepository;
        this.messageRepository = messageRepository;
        this.readRepository = readRepository;
        this.userRepository = userRepository;
        this.rechargeOrderRepository = rechargeOrderRepository;
        this.withdrawOrderRepository = withdrawOrderRepository;
    }

    /**
     * 查询用户通知概览。未读站内信来自已读表差集，弹窗数量来自当前有效配置。
     */
    @Transactional(readOnly = true)
    public NotificationOverviewResponse overview(Long userId) {
        var user = requireExistingUser(userId);
        return new NotificationOverviewResponse(
                messageRepository.countUnreadMessages(user.getId(), user.getVipLevel(), user.getRole()),
                popupRepository.findActivePopups(Instant.now()).size()
        );
    }

    /**
     * 查询当前有效弹窗。弹窗只负责展示公告，不写入用户状态，也不影响站内信已读状态。
     */
    @Transactional(readOnly = true)
    public List<NotificationPopupResponse> activePopups() {
        return popupRepository.findActivePopups(Instant.now()).stream()
                .map(this::toPopupResponse)
                .toList();
    }

    /**
     * 查询用户收件箱。广播消息和定向消息统一展示，已读状态通过独立表合并。
     */
    @Transactional(readOnly = true)
    public List<StationMessageResponse> inbox(Long userId) {
        var user = requireExistingUser(userId);
        var messages = messageRepository.findVisibleMessages(user.getId(), user.getVipLevel(), user.getRole());
        var messageIds = messages.stream().map(StationMessage::getId).toList();
        var reads = messageIds.isEmpty()
                ? Map.<Long, StationMessageRead>of()
                : readRepository.findByUserIdAndMessageIdIn(userId, messageIds).stream()
                        .collect(Collectors.toMap(StationMessageRead::getMessageId, Function.identity()));
        var userMap = userMap(messages);
        return messages.stream()
                .map(message -> toMessageResponse(message, reads.get(message.getId()), userMap))
                .toList();
    }

    /**
     * 标记站内信已读。只有用户可见的消息允许标记，重复标记直接返回原状态保证幂等。
     */
    @Transactional
    public StationMessageResponse markRead(Long userId, Long messageId) {
        var user = requireExistingUser(userId);
        var message = messageRepository.findById(messageId)
                .orElseThrow(() -> new BusinessException("MESSAGE_NOT_FOUND", "站内信不存在"));
        ensureMessageVisible(user, message);
        var read = readRepository.findByMessageIdAndUserId(messageId, userId).orElseGet(() -> createReadRecord(userId, messageId));
        return toMessageResponse(message, read, userMap(List.of(message)));
    }

    /**
     * 后台查询全部弹窗配置，包含未生效、已过期和停用弹窗，方便运营维护。
     */
    @Transactional(readOnly = true)
    public List<NotificationPopupResponse> adminPopups() {
        return popupRepository.findAllByOrderBySortOrderAscIdDesc().stream()
                .map(this::toPopupResponse)
                .toList();
    }

    /**
     * 后台新增弹窗配置。配置只影响后续前台弹窗读取，不生成站内信或用户状态。
     */
    @Transactional
    public NotificationPopupResponse createPopup(SaveNotificationPopupRequest request) {
        var popup = new NotificationPopup();
        fillPopup(popup, request);
        return toPopupResponse(popupRepository.save(popup));
    }

    /**
     * 后台更新弹窗配置。时间窗口和启停会改变前台可见性，但不修改已展示用户状态。
     */
    @Transactional
    public NotificationPopupResponse updatePopup(Long popupId, SaveNotificationPopupRequest request) {
        var popup = popupRepository.findById(popupId)
                .orElseThrow(() -> new BusinessException("POPUP_NOT_FOUND", "公告弹窗不存在"));
        fillPopup(popup, request);
        return toPopupResponse(popupRepository.save(popup));
    }

    /**
     * 后台删除弹窗配置。删除只影响弹窗展示，不删除站内信或任何业务数据。
     */
    @Transactional
    public void deletePopup(Long popupId) {
        if (!popupRepository.existsById(popupId)) {
            throw new BusinessException("POPUP_NOT_FOUND", "公告弹窗不存在");
        }
        popupRepository.deleteById(popupId);
    }

    /**
     * 后台查询全部站内信，管理员用它核对广播、定向消息和发送来源。
     */
    @Transactional(readOnly = true)
    public List<StationMessageResponse> adminMessages() {
        var messages = messageRepository.findAllByOrderByIdDesc();
        var userMap = userMap(messages);
        return messages.stream()
                .map(message -> toMessageResponse(message, null, userMap))
                .toList();
    }

    /**
     * 后台发送站内信。全站广播不指定收件人，定向消息必须先校验会员存在。
     */
    @Transactional
    public StationMessageResponse sendMessage(Long adminId, SendStationMessageRequest request) {
        var message = new StationMessage();
        applyMessageTarget(message, request);
        message.setTitle(request.title().trim());
        message.setContent(request.content().trim());
        message.setCreatedBy(adminId);
        var saved = messageRepository.save(message);
        return toMessageResponse(saved, null, userMap(List.of(saved)));
    }

    /**
     * 查询后台提醒概览。提醒只实时统计待审充值和提现订单，不创建重复提醒记录。
     */
    @Transactional(readOnly = true)
    public AdminNotificationOverviewResponse adminOverview() {
        var pendingRecharges = rechargeOrderRepository.countByStatus(WalletOrderStatus.PENDING);
        var pendingWithdraws = withdrawOrderRepository.countByStatus(WalletOrderStatus.PENDING);
        return new AdminNotificationOverviewResponse(
                pendingRecharges,
                pendingWithdraws,
                pendingRecharges + pendingWithdraws
        );
    }

    /**
     * 校验并写入弹窗配置。结束时间早于开始时间会导致运营预期错误，因此直接拒绝。
     */
    private void fillPopup(NotificationPopup popup, SaveNotificationPopupRequest request) {
        if (request.startAt() != null && request.endAt() != null && request.endAt().isBefore(request.startAt())) {
            throw new BusinessException("POPUP_TIME_INVALID", "结束时间不能早于开始时间");
        }
        popup.setTitle(request.title().trim());
        popup.setContent(request.content().trim());
        popup.setSortOrder(request.sortOrder());
        popup.setEnabled(request.enabled());
        popup.setStartAt(request.startAt());
        popup.setEndAt(request.endAt());
    }

    /**
     * 根据后台选择写入站内信目标范围。每种目标只保留自己的条件字段，避免历史表单值导致误投递。
     */
    private void applyMessageTarget(StationMessage message, SendStationMessageRequest request) {
        message.setTargetType(request.targetType());
        message.setRecipientUserId(null);
        message.setTargetVipLevel(null);
        message.setTargetRole(null);

        if (request.targetType() == StationMessageTargetType.ALL) {
            return;
        }
        if (request.targetType() == StationMessageTargetType.USER) {
            if (request.recipientUserId() == null) {
                throw new BusinessException("MESSAGE_RECIPIENT_REQUIRED", "定向消息必须指定会员 ID");
            }
            userRepository.findById(request.recipientUserId())
                    .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "收件会员不存在"));
            message.setRecipientUserId(request.recipientUserId());
            return;
        }
        if (request.targetType() == StationMessageTargetType.VIP) {
            if (request.targetVipLevel() == null) {
                throw new BusinessException("MESSAGE_VIP_REQUIRED", "VIP 消息必须指定目标等级");
            }
            message.setTargetVipLevel(request.targetVipLevel());
            return;
        }
        if (request.targetRole() == null) {
            throw new BusinessException("MESSAGE_ROLE_REQUIRED", "角色消息必须指定目标角色");
        }
        message.setTargetRole(request.targetRole());
    }

    /**
     * 读取当前用户资料，消息目标判断依赖实时 VIP 等级和角色，而不是只依赖 JWT 里的最小身份。
     */
    private User requireExistingUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "用户不存在"));
    }

    /**
     * 校验用户是否可见某条站内信，防止用户标记或读取不属于自己的目标消息。
     */
    private void ensureMessageVisible(User user, StationMessage message) {
        var visible = switch (message.getTargetType()) {
            case ALL -> true;
            case USER -> message.getRecipientUserId() != null && message.getRecipientUserId().equals(user.getId());
            case VIP -> message.getTargetVipLevel() != null && user.getVipLevel() >= message.getTargetVipLevel();
            case ROLE -> message.getTargetRole() != null && message.getTargetRole() == user.getRole();
        };
        if (!visible) {
            throw new BusinessException("MESSAGE_NOT_FOUND", "站内信不存在");
        }
    }

    /**
     * 创建已读记录。数据库唯一约束作为并发兜底，重复写入时回读原记录保持接口幂等。
     */
    private StationMessageRead createReadRecord(Long userId, Long messageId) {
        try {
            var readRecord = new StationMessageRead();
            readRecord.setMessageId(messageId);
            readRecord.setUserId(userId);
            return readRepository.save(readRecord);
        } catch (DataIntegrityViolationException exception) {
            return readRepository.findByMessageIdAndUserId(messageId, userId)
                    .orElseThrow(() -> exception);
        }
    }

    /**
     * 批量构建用户账号映射，后台列表用于展示收件人和发送管理员账号。
     */
    private Map<Long, User> userMap(List<StationMessage> messages) {
        var userIds = messages.stream()
                .flatMap(message -> Stream.of(message.getCreatedBy(), message.getRecipientUserId()))
                .filter(id -> id != null)
                .distinct()
                .toList();
        if (userIds.isEmpty()) {
            return Map.of();
        }
        return userRepository.findAllById(userIds).stream()
                .collect(Collectors.toMap(User::getId, Function.identity(), (left, right) -> left));
    }

    /**
     * 转换弹窗响应，前台和后台共用同一份弹窗结构。
     */
    private NotificationPopupResponse toPopupResponse(NotificationPopup popup) {
        return new NotificationPopupResponse(
                popup.getId(),
                popup.getTitle(),
                popup.getContent(),
                popup.getSortOrder(),
                popup.getEnabled(),
                popup.getStartAt(),
                popup.getEndAt(),
                popup.getCreatedAt(),
                popup.getUpdatedAt()
        );
    }

    /**
     * 转换站内信响应。用户侧带已读状态，后台侧 read 字段为空表示不按单个用户判断。
     */
    private StationMessageResponse toMessageResponse(
            StationMessage message,
            StationMessageRead read,
            Map<Long, User> userMap
    ) {
        var recipient = message.getRecipientUserId() == null ? null : userMap.get(message.getRecipientUserId());
        var creator = userMap.get(message.getCreatedBy());
        return new StationMessageResponse(
                message.getId(),
                message.getTargetType(),
                message.getRecipientUserId(),
                recipient == null ? null : recipient.getAccount(),
                message.getTargetVipLevel(),
                message.getTargetRole(),
                message.getTitle(),
                message.getContent(),
                message.getCreatedBy(),
                creator == null ? null : creator.getAccount(),
                read == null ? null : true,
                read == null ? null : read.getReadAt(),
                message.getCreatedAt()
        );
    }
}