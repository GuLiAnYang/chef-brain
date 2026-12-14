package com.chefbrain.modules.dashboard.service.impl;

import com.chefbrain.modules.dashboard.dto.DailyStatsDto;
import com.chefbrain.modules.dashboard.dto.DashboardStatsDto;
import com.chefbrain.modules.dashboard.dto.LabelCountDto;
import com.chefbrain.modules.dashboard.dto.PreferenceStatsDto;
import com.chefbrain.modules.dashboard.dto.RecipeRankDto;
import com.chefbrain.modules.dashboard.service.DashboardService;
import com.chefbrain.modules.interaction.mapper.RecipeReviewMapper;
import com.chefbrain.modules.interaction.mapper.UserRecipeFavoriteMapper;
import com.chefbrain.modules.profile.mapper.UserPreferenceMapper;
import com.chefbrain.modules.recipe.service.RecipeService;
import com.chefbrain.modules.tools.mapper.UserShoppingListRecipeMapper;
import com.chefbrain.modules.user.service.UserService;
import com.chefbrain.modules.user.mapper.UserMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author Anyang
 * @version 1.0.0
 * @date 2025/11/14 08:11:57
 * @description 运营面板服务接口实现类
 */
@Slf4j
@Service
public class DashboardServiceImpl implements DashboardService {

    @Autowired
    private UserService userService;
    @Autowired
    private RecipeService recipeService;
    @Autowired
    private RecipeReviewMapper reviewMapper;
    @Autowired
    private UserMapper userMapper;

    // (!!) 2. 注入所有新 Mappers
    @Autowired
    private UserPreferenceMapper userPreferenceMapper;
    @Autowired
    private UserRecipeFavoriteMapper userRecipeFavoriteMapper;
    @Autowired
    private UserShoppingListRecipeMapper userShoppingListRecipeMapper;


    @Override
    public DashboardStatsDto getDashboardStats() {
        log.info("[Admin-Dashboard] Service: 正在查询核心统计数据...");

        // 1. (MyBatis-Plus) 调用 IService 自带的 count()
        long userCount = userService.count();
        long recipeCount = recipeService.count();
        long reviewCount = reviewMapper.selectCount(null);

        // (!!) 3. 新增：调用异常评论统计
        long badReviewCount = reviewMapper.countBadReviews();

        log.info("[Admin-Dashboard] Service: 查询完成 (Users: {}, Recipes: {}, Reviews: {}, BadReviews: {})",
                userCount, recipeCount, reviewCount, badReviewCount);

        // (!!) 4. 返回新 DTO
        return new DashboardStatsDto(userCount, recipeCount, reviewCount, badReviewCount);
    }

    /**
     * (!!) 5. 实现 ECharts API (7日用户)
     */
    @Override
    public List<DailyStatsDto> getDailyUserStats() {
        log.info("[Admin-Dashboard] Service: 正在查询7日用户注册数据...");
        return userMapper.getDailyUserRegistrationStats();
    }

    /**
     * (!!) 6. 实现 ECharts API (偏好统计)
     */
    @Override
    public PreferenceStatsDto getPreferenceStats() {
        log.info("[Admin-Dashboard] Service: 正在查询用户偏好统计...");
        List<LabelCountDto> tasteStats = userPreferenceMapper.getTasteStats();
        List<LabelCountDto> goalStats = userPreferenceMapper.getHealthGoalStats();
        return new PreferenceStatsDto(tasteStats, goalStats);
    }

    /**
     * (!!) 7. 实现排行榜 API (收藏)
     */
    @Override
    public List<RecipeRankDto> getTopFavoritedRecipes() {
        log.info("[Admin-Dashboard] Service: 正在查询收藏排行榜 Top 5...");
        return userRecipeFavoriteMapper.getTopFavoritedRecipes();
    }

    /**
     * (!!) 8. 实现排行榜 API (待购)
     */
    @Override
    public List<RecipeRankDto> getTopShoppingListRecipes() {
        log.info("[Admin-Dashboard] Service: Gettings top shopping list recipes...");
        return userShoppingListRecipeMapper.getTopShoppingListRecipes();
    }
}
