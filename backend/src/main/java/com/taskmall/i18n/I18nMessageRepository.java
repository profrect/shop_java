package com.taskmall.i18n;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * 多语言文案仓储，负责按语言读取文案资源和后台配置管理。
 */
public interface I18nMessageRepository extends JpaRepository<I18nMessage, Long> {

    /**
     * 查询全部文案，后台按语言和键名展示维护列表。
     */
    List<I18nMessage> findAllByOrderByLanguageCodeAscMessageKeyAscIdAsc();

    /**
     * 查询指定语言文案，前台加载资源包时使用该口径。
     */
    List<I18nMessage> findByLanguageCodeOrderByMessageKeyAsc(String languageCode);

    /**
     * 按语言和键名查询文案，保存时用于新增或覆盖同一键。
     */
    Optional<I18nMessage> findByLanguageCodeAndMessageKey(String languageCode, String messageKey);
}