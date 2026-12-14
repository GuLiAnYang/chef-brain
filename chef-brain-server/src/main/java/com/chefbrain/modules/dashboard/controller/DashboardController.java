package com.chefbrain.modules.dashboard.controller;

import com.chefbrain.common.domain.R;
import com.chefbrain.modules.dashboard.dto.DailyStatsDto;
import com.chefbrain.modules.dashboard.dto.DashboardStatsDto;
import com.chefbrain.modules.dashboard.dto.PreferenceStatsDto;
import com.chefbrain.modules.dashboard.dto.RecipeRankDto;
import com.chefbrain.modules.dashboard.service.DashboardService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author Anyang
 * @version 1.0.0
 * @date 2025/11/14 11:11:21
 * @description 运营模板
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/admin/dashboard")
@PreAuthorize("hasRole('ADMIN')")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    /**
     * (Admin) 获取运营面板统计数据 (K-V 卡片)
     * GET /api/v1/admin/dashboard/stats
     */
    @GetMapping("/stats")
    public R<DashboardStatsDto> getDashboardStats() {
        log.info("收到 (Admin) 运营面板统计请求...");
        DashboardStatsDto stats = dashboardService.getDashboardStats();
        return R.success(stats);
    }

    /**
     * (Admin) 获取7日用户增长数据 (ECharts)
     * GET /api/v1/admin/dashboard/stats/daily-users
     */
    @GetMapping("/stats/daily-users")
    public R<List<DailyStatsDto>> getDailyUserStats() {
        log.info("收到 (Admin) ECharts 7日用户统计请求...");
        List<DailyStatsDto> dailyStats = dashboardService.getDailyUserStats();
        return R.success(dailyStats);
    }

    /**
     * 2. 新增：(Admin) 获取偏好统计 (ECharts)
     * GET /api/v1/admin/dashboard/stats/preferences
     */
    @GetMapping("/stats/preferences")
    public R<PreferenceStatsDto> getPreferenceStats() {
        log.info("收到 (Admin) ECharts 偏好统计请求...");
        PreferenceStatsDto preferenceStats = dashboardService.getPreferenceStats();
        return R.success(preferenceStats);
    }

    /**
     * 3. 新增：(Admin) 获取收藏排行榜 (Table)
     * GET /api/v1/admin/dashboard/stats/top-favorited
     */
    @GetMapping("/stats/top-favorited")
    public R<List<RecipeRankDto>> getTopFavoritedRecipes() {
        log.info("收到 (Admin) 收藏排行榜请求...");
        List<RecipeRankDto> rankList = dashboardService.getTopFavoritedRecipes();
        return R.success(rankList);
    }

    /**
     * 4. 新增：(Admin) 获取待购清单排行榜 (Table)
     * GET /api/v1/admin/dashboard/stats/top-shopping-list
     */
    @GetMapping("/stats/top-shopping-list")
    public R<List<RecipeRankDto>> getTopShoppingListRecipes() {
        log.info("收到 (Admin) 待购清单排行榜请求...");
        List<RecipeRankDto> rankList = dashboardService.getTopShoppingListRecipes();
        return R.success(rankList);
    }
}
