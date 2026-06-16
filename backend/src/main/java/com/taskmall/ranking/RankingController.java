package com.taskmall.ranking;

import com.taskmall.common.ApiResponse;
import com.taskmall.ranking.dto.OperationRankingEntryResponse;
import com.taskmall.ranking.dto.RankingItemResponse;
import com.taskmall.ranking.dto.RankingOverviewResponse;
import com.taskmall.ranking.dto.SaveOperationRankingEntryRequest;
import com.taskmall.security.SecurityContext;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 排行榜接口入口，前台读取展示榜单，后台维护运营展示数据。
 */
@RestController
@RequestMapping("/rankings")
public class RankingController {

    private final RankingService rankingService;

    /**
     * 注入排行榜服务，控制器只负责访问边界、路径编排和统一响应包装。
     */
    public RankingController(RankingService rankingService) {
        this.rankingService = rankingService;
    }

    /**
     * 查询前台排行榜总览，首页滚动名单和排行榜页共用该接口保持展示口径一致。
     */
    @GetMapping("/overview")
    public ApiResponse<RankingOverviewResponse> overview() {
        return ApiResponse.ok(rankingService.overview());
    }

    /**
     * 查询单个榜单类型，前台切换收益榜、充值榜和任务收益榜时使用。
     */
    @GetMapping
    public ApiResponse<List<RankingItemResponse>> ranking(
            @RequestParam RankingType type,
            @RequestParam(defaultValue = "20") int limit
    ) {
        return ApiResponse.ok(rankingService.ranking(type, limit));
    }

    /**
     * 后台查询运营展示榜单数据，真实业务排行不可在此接口中编辑。
     */
    @GetMapping("/admin/operation-entries")
    public ApiResponse<List<OperationRankingEntryResponse>> adminEntries() {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(rankingService.adminEntries());
    }

    /**
     * 后台新增运营展示数据，数据只进入展示表，不进入钱包或报表真实口径。
     */
    @PostMapping("/admin/operation-entries")
    public ApiResponse<OperationRankingEntryResponse> createEntry(@Valid @RequestBody SaveOperationRankingEntryRequest request) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(rankingService.createEntry(request));
    }

    /**
     * 后台更新运营展示数据，更新只影响前台混排展示，不回写真实业务表。
     */
    @PutMapping("/admin/operation-entries/{entryId}")
    public ApiResponse<OperationRankingEntryResponse> updateEntry(
            @PathVariable Long entryId,
            @Valid @RequestBody SaveOperationRankingEntryRequest request
    ) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(rankingService.updateEntry(entryId, request));
    }

    /**
     * 后台删除运营展示数据，删除不影响任何真实资金、充值或任务记录。
     */
    @DeleteMapping("/admin/operation-entries/{entryId}")
    public ApiResponse<Void> deleteEntry(@PathVariable Long entryId) {
        SecurityContext.requireAdmin();
        rankingService.deleteEntry(entryId);
        return ApiResponse.ok(null);
    }
}