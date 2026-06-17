package com.taskmall.bot;

import com.taskmall.bot.dto.BotAutoReplyResponse;
import com.taskmall.bot.dto.BotConfigResponse;
import com.taskmall.bot.dto.SaveBotAutoReplyRequest;
import com.taskmall.bot.dto.SaveBotConfigRequest;
import com.taskmall.common.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 机器人配置服务，只维护机器人资料和自动回复规则，不主动调用外部 Bot API。
 */
@Service
public class BotService {

    private final BotConfigRepository botConfigRepository;
    private final BotAutoReplyRepository autoReplyRepository;

    public BotService(BotConfigRepository botConfigRepository, BotAutoReplyRepository autoReplyRepository) {
        this.botConfigRepository = botConfigRepository;
        this.autoReplyRepository = autoReplyRepository;
    }

    @Transactional(readOnly = true)
    public List<BotConfigResponse> adminBots() {
        return botConfigRepository.findAllByOrderByIdDesc().stream()
                .map(this::toBotResponse)
                .toList();
    }

    @Transactional
    public BotConfigResponse createBot(SaveBotConfigRequest request) {
        if (request.token() == null || request.token().isBlank()) {
            throw new BusinessException("BOT_TOKEN_REQUIRED", "新增机器人必须填写 Token");
        }
        var bot = new BotConfig();
        fillBot(bot, request, true);
        return toBotResponse(botConfigRepository.save(bot));
    }

    @Transactional
    public BotConfigResponse updateBot(Long botId, SaveBotConfigRequest request) {
        var bot = botConfigRepository.findById(botId)
                .orElseThrow(() -> new BusinessException("BOT_NOT_FOUND", "机器人不存在"));
        fillBot(bot, request, false);
        return toBotResponse(botConfigRepository.save(bot));
    }

    @Transactional
    public void deleteBot(Long botId) {
        var bot = botConfigRepository.findById(botId)
                .orElseThrow(() -> new BusinessException("BOT_NOT_FOUND", "机器人不存在"));
        autoReplyRepository.deleteByBotId(botId);
        autoReplyRepository.flush();
        botConfigRepository.delete(bot);
    }

    @Transactional(readOnly = true)
    public List<BotAutoReplyResponse> adminAutoReplies() {
        var botsById = botConfigRepository.findAll().stream()
                .collect(Collectors.toMap(BotConfig::getId, Function.identity()));
        return autoReplyRepository.findAllByOrderBySortOrderAscIdDesc().stream()
                .map(reply -> toReplyResponse(reply, botsById))
                .toList();
    }

    @Transactional
    public BotAutoReplyResponse createAutoReply(SaveBotAutoReplyRequest request) {
        var reply = new BotAutoReply();
        fillReply(reply, request);
        var saved = autoReplyRepository.save(reply);
        var botsById = botConfigRepository.findAllById(nullableIds(saved.getBotId())).stream()
                .collect(Collectors.toMap(BotConfig::getId, Function.identity()));
        return toReplyResponse(saved, botsById);
    }

    @Transactional
    public BotAutoReplyResponse updateAutoReply(Long replyId, SaveBotAutoReplyRequest request) {
        var reply = autoReplyRepository.findById(replyId)
                .orElseThrow(() -> new BusinessException("BOT_AUTO_REPLY_NOT_FOUND", "自动回复规则不存在"));
        fillReply(reply, request);
        var saved = autoReplyRepository.save(reply);
        var botsById = botConfigRepository.findAllById(nullableIds(saved.getBotId())).stream()
                .collect(Collectors.toMap(BotConfig::getId, Function.identity()));
        return toReplyResponse(saved, botsById);
    }

    @Transactional
    public void deleteAutoReply(Long replyId) {
        if (!autoReplyRepository.existsById(replyId)) {
            throw new BusinessException("BOT_AUTO_REPLY_NOT_FOUND", "自动回复规则不存在");
        }
        autoReplyRepository.deleteById(replyId);
    }

    private void fillBot(BotConfig bot, SaveBotConfigRequest request, boolean creating) {
        bot.setName(request.name().trim());
        bot.setUsername(cleanOptional(request.username()));
        var token = cleanOptional(request.token());
        if (creating || token != null) {
            bot.setToken(token);
        }
        bot.setWebhookUrl(cleanOptional(request.webhookUrl()));
        bot.setDescription(cleanOptional(request.description()));
        bot.setRemark(cleanOptional(request.remark()));
        bot.setEnabled(request.enabled() == null || request.enabled());
    }

    private void fillReply(BotAutoReply reply, SaveBotAutoReplyRequest request) {
        if (request.botId() != null && !botConfigRepository.existsById(request.botId())) {
            throw new BusinessException("BOT_NOT_FOUND", "关联机器人不存在");
        }
        if ((request.replyContent() == null || request.replyContent().isBlank())
                && (request.imageUrl() == null || request.imageUrl().isBlank())) {
            throw new BusinessException("BOT_AUTO_REPLY_CONTENT_EMPTY", "回复内容和图片至少填写一项");
        }
        reply.setBotId(request.botId());
        reply.setKeyword(request.keyword().trim());
        reply.setImageUrl(cleanOptional(request.imageUrl()));
        reply.setReplyContent(cleanOptional(request.replyContent()));
        reply.setSortOrder(request.sortOrder() == null ? 0 : request.sortOrder());
        reply.setEnabled(request.enabled() == null || request.enabled());
    }

    private BotConfigResponse toBotResponse(BotConfig bot) {
        return new BotConfigResponse(
                bot.getId(),
                bot.getName(),
                bot.getUsername(),
                maskToken(bot.getToken()),
                bot.getToken() != null && !bot.getToken().isBlank(),
                bot.getWebhookUrl(),
                bot.getDescription(),
                bot.getRemark(),
                bot.getEnabled(),
                bot.getCreatedAt(),
                bot.getUpdatedAt()
        );
    }

    private BotAutoReplyResponse toReplyResponse(BotAutoReply reply, Map<Long, BotConfig> botsById) {
        var bot = reply.getBotId() == null ? null : botsById.get(reply.getBotId());
        return new BotAutoReplyResponse(
                reply.getId(),
                reply.getBotId(),
                bot == null ? null : bot.getName(),
                reply.getKeyword(),
                reply.getImageUrl(),
                reply.getReplyContent(),
                reply.getSortOrder(),
                reply.getEnabled(),
                reply.getCreatedAt(),
                reply.getUpdatedAt()
        );
    }

    private List<Long> nullableIds(Long id) {
        return id == null ? List.of() : List.of(id);
    }

    private String maskToken(String token) {
        if (token == null || token.isBlank()) {
            return null;
        }
        var value = token.trim();
        if (value.length() <= 8) {
            return "****";
        }
        return value.substring(0, 4) + "****" + value.substring(value.length() - 4);
    }

    private String cleanOptional(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}