package com.chefbrain.modules.dashboard.service;

import com.chefbrain.modules.dashboard.dto.DailyStatsDto;
import com.chefbrain.modules.dashboard.dto.DashboardStatsDto;
import com.chefbrain.modules.dashboard.dto.PreferenceStatsDto;
import com.chefbrain.modules.dashboard.dto.RecipeRankDto;

import java.util.List;

/**
 * (Admin) 运营面板服务接口
 * @author Anyang
 */
public interface DashboardService {

    /**
     * 获取核心统计数据 (K-V 卡片)
     * @return 统计 DTO
     */
    DashboardStatsDto getDashboardStats();

    /**
     * 获取每日用户增长统计 (ECharts 折线图)
     * @return 列表
     */
    List<DailyStatsDto> getDailyUserStats();

    /**
     * (!!) 3. 新增：获取用户偏好统计 (ECharts 饼图)
     * @return 包含两种统计的 DTO
     */
    PreferenceStatsDto getPreferenceStats();

    /**
     * (!!) 4. 新增：获取收藏排行榜
     * @return 列表
     */
    List<RecipeRankDto> getTopFavoritedRecipes();

    /**
     * (!!) 5. 新增：获取待购清单排行榜
     * @return 列表
     */
    List<RecipeRankDto> getTopShoppingListRecipes();
}
