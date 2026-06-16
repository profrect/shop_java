package com.taskmall.i18n;

import com.taskmall.common.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 多语言业务服务，统一处理语言启停、默认语言、资源回落和后台文案维护。
 */
@Service
public class I18nService {

    private static final String FALLBACK_LANGUAGE = "zh-CN";

    private final I18nLanguageRepository languageRepository;
    private final I18nMessageRepository messageRepository;

    /**
     * 注入语言和文案仓储，服务层负责保证默认语言唯一和前台资源可回落。
     */
    public I18nService(I18nLanguageRepository languageRepository, I18nMessageRepository messageRepository) {
        this.languageRepository = languageRepository;
        this.messageRepository = messageRepository;
    }

    /**
     * 查询前台启用语言，停用语言保留后台数据但不开放给用户切换。
     */
    @Transactional(readOnly = true)
    public List<I18nLanguageResponse> enabledLanguages() {
        return languageRepository.findByEnabledTrueOrderBySortOrderAscIdAsc().stream()
                .map(this::toLanguageResponse)
                .toList();
    }

    /**
     * 加载前台语言资源。目标语言不存在、未启用或缺少文案时回落默认语言，避免页面入口空白。
     */
    @Transactional(readOnly = true)
    public I18nBundleResponse bundle(String requestedLanguage) {
        var defaultLanguage = defaultLanguageCode();
        var language = resolveEnabledLanguage(requestedLanguage, defaultLanguage);
        var messages = new LinkedHashMap<String, String>();
        messageRepository.findByLanguageCodeOrderByMessageKeyAsc(defaultLanguage)
                .forEach(message -> messages.put(message.getMessageKey(), message.getMessageValue()));
        if (!defaultLanguage.equals(language)) {
            messageRepository.findByLanguageCodeOrderByMessageKeyAsc(language)
                    .forEach(message -> messages.put(message.getMessageKey(), message.getMessageValue()));
        }
        return new I18nBundleResponse(language, defaultLanguage, messages, enabledLanguages());
    }

    /**
     * 查询后台全部语言，包含停用语言，方便运营恢复或调整排序。
     */
    @Transactional(readOnly = true)
    public List<I18nLanguageResponse> adminLanguages() {
        return languageRepository.findAllByOrderBySortOrderAscIdAsc().stream()
                .map(this::toLanguageResponse)
                .toList();
    }

    /**
     * 后台保存语言配置。默认语言切换会在同一事务内清除其他默认标记，保证回落口径唯一。
     */
    @Transactional
    public I18nLanguageResponse saveLanguage(Long id, SaveI18nLanguageRequest request) {
        var code = normalizeLanguageCode(request.code());
        var language = id == null
                ? new I18nLanguage()
                : languageRepository.findById(id).orElseThrow(() -> new BusinessException("I18N_LANGUAGE_NOT_FOUND", "语言不存在"));
        if (id == null && languageRepository.existsByCode(code)) {
            throw new BusinessException("I18N_LANGUAGE_EXISTS", "语言编码已存在");
        }
        if (id != null && !language.getCode().equals(code)) {
            languageRepository.findByCode(code).ifPresent(conflict -> {
                throw new BusinessException("I18N_LANGUAGE_EXISTS", "语言编码已存在");
            });
        }

        language.setCode(code);
        language.setName(request.name().trim());
        language.setNativeName(request.nativeName().trim());
        language.setEnabled(request.enabled());
        language.setDefaultLanguage(request.defaultLanguage());
        language.setSortOrder(request.sortOrder());
        var saved = languageRepository.save(language);
        if (Boolean.TRUE.equals(saved.getDefaultLanguage())) {
            clearOtherDefaultLanguages(saved.getId());
        }
        ensureAtLeastOneDefaultLanguage();
        return toLanguageResponse(saved);
    }

    /**
     * 查询后台全部文案，运营在这里维护不同语言的固定入口和提示语。
     */
    @Transactional(readOnly = true)
    public List<I18nMessageResponse> adminMessages() {
        return messageRepository.findAllByOrderByLanguageCodeAscMessageKeyAscIdAsc().stream()
                .map(this::toMessageResponse)
                .toList();
    }

    /**
     * 后台保存文案。语言必须先存在，避免出现无法被前台切换器选择的孤立文案。
     */
    @Transactional
    public I18nMessageResponse saveMessage(Long id, SaveI18nMessageRequest request) {
        var languageCode = normalizeLanguageCode(request.languageCode());
        ensureLanguageExists(languageCode);
        var messageKey = request.messageKey().trim();
        var message = id == null
                ? messageRepository.findByLanguageCodeAndMessageKey(languageCode, messageKey).orElseGet(I18nMessage::new)
                : messageRepository.findById(id).orElseThrow(() -> new BusinessException("I18N_MESSAGE_NOT_FOUND", "文案不存在"));
        message.setLanguageCode(languageCode);
        message.setMessageKey(messageKey);
        message.setMessageValue(request.messageValue().trim());
        message.setDescription(cleanOptional(request.description()));
        return toMessageResponse(messageRepository.save(message));
    }

    /**
     * 根据请求语言和默认语言解析可用语言，目标语言不可用时直接回落默认语言。
     */
    public String resolveEnabledLanguage(String requestedLanguage, String defaultLanguage) {
        var language = normalizeOptionalLanguageCode(requestedLanguage);
        if (language == null) {
            return defaultLanguage;
        }
        return languageRepository.findByCode(language)
                .filter(I18nLanguage::getEnabled)
                .map(I18nLanguage::getCode)
                .orElse(defaultLanguage);
    }

    /**
     * 获取默认语言编码。若配置缺失则回落中文，保证老库升级后接口仍可用。
     */
    public String defaultLanguageCode() {
        return languageRepository.findFirstByDefaultLanguageTrueOrderBySortOrderAscIdAsc()
                .map(I18nLanguage::getCode)
                .orElse(FALLBACK_LANGUAGE);
    }

    /**
     * 校验语言是否存在，内容配置选择语言时不能写入无效编码。
     */
    public void ensureLanguageExists(String languageCode) {
        if (!languageRepository.existsByCode(languageCode)) {
            throw new BusinessException("I18N_LANGUAGE_NOT_FOUND", "语言不存在");
        }
    }

    /**
     * 标准化必填语言编码，统一大小写格式，避免 en-us 和 en-US 被当成两种语言。
     */
    public String normalizeLanguageCode(String languageCode) {
        var normalized = normalizeOptionalLanguageCode(languageCode);
        if (normalized == null) {
            throw new BusinessException("I18N_LANGUAGE_CODE_REQUIRED", "语言编码不能为空");
        }
        return normalized;
    }

    /**
     * 标准化可选语言编码。只处理常见 language-region 格式，避免无意义编码进入查询条件。
     */
    public String normalizeOptionalLanguageCode(String languageCode) {
        if (languageCode == null || languageCode.isBlank()) {
            return null;
        }
        var parts = languageCode.trim().replace('_', '-').split("-", 2);
        if (parts.length == 1) {
            return parts[0].toLowerCase(Locale.ROOT);
        }
        return parts[0].toLowerCase(Locale.ROOT) + "-" + parts[1].toUpperCase(Locale.ROOT);
    }

    /**
     * 清除其他默认语言标记，保证默认回落语言只有一个。
     */
    private void clearOtherDefaultLanguages(Long activeLanguageId) {
        languageRepository.findAll().stream()
                .filter(language -> !language.getId().equals(activeLanguageId))
                .filter(language -> Boolean.TRUE.equals(language.getDefaultLanguage()))
                .forEach(language -> {
                    language.setDefaultLanguage(false);
                    languageRepository.save(language);
                });
    }

    /**
     * 保证至少存在一个默认语言。若运营取消全部默认，则优先把中文设为默认。
     */
    private void ensureAtLeastOneDefaultLanguage() {
        if (languageRepository.findFirstByDefaultLanguageTrueOrderBySortOrderAscIdAsc().isPresent()) {
            return;
        }
        var fallback = languageRepository.findByCode(FALLBACK_LANGUAGE)
                .orElseGet(() -> languageRepository.findAllByOrderBySortOrderAscIdAsc().stream().findFirst()
                        .orElseThrow(() -> new BusinessException("I18N_LANGUAGE_EMPTY", "至少需要配置一个语言")));
        fallback.setDefaultLanguage(true);
        languageRepository.save(fallback);
    }

    /**
     * 清理可选文本，空字符串统一存为空值，避免后台列表出现无意义空白说明。
     */
    private String cleanOptional(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    /**
     * 将语言实体转换为响应模型，前后台共享这份展示结构。
     */
    private I18nLanguageResponse toLanguageResponse(I18nLanguage language) {
        return new I18nLanguageResponse(
                language.getId(),
                language.getCode(),
                language.getName(),
                language.getNativeName(),
                language.getEnabled(),
                language.getDefaultLanguage(),
                language.getSortOrder(),
                language.getCreatedAt(),
                language.getUpdatedAt()
        );
    }

    /**
     * 将文案实体转换为响应模型，后台可直接展示键、值和说明。
     */
    private I18nMessageResponse toMessageResponse(I18nMessage message) {
        return new I18nMessageResponse(
                message.getId(),
                message.getLanguageCode(),
                message.getMessageKey(),
                message.getMessageValue(),
                message.getDescription(),
                message.getCreatedAt(),
                message.getUpdatedAt()
        );
    }
}