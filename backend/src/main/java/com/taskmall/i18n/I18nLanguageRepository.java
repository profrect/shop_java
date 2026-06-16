package com.taskmall.i18n;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * 语言配置仓储，负责前台启用语言和后台全量语言维护的数据读取。
 */
public interface I18nLanguageRepository extends JpaRepository<I18nLanguage, Long> {

    /**
     * 查询全部语言配置，后台按排序维护启停和默认语言。
     */
    List<I18nLanguage> findAllByOrderBySortOrderAscIdAsc();

    /**
     * 查询启用语言，前台切换器只展示运营确认开放的语言。
     */
    List<I18nLanguage> findByEnabledTrueOrderBySortOrderAscIdAsc();

    /**
     * 按语言编码查询配置，用于保存内容和加载文案前校验语言是否存在。
     */
    Optional<I18nLanguage> findByCode(String code);

    /**
     * 查询默认语言，内容和文案缺失时优先回落到这份语言。
     */
    Optional<I18nLanguage> findFirstByDefaultLanguageTrueOrderBySortOrderAscIdAsc();

    /**
     * 判断语言编码是否已经存在，新增语言时避免重复编码破坏翻译关联。
     */
    boolean existsByCode(String code);
}