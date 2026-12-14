package com.chefbrain.modules.recommend.controller;

import com.chefbrain.common.domain.R;
import com.chefbrain.modules.recipe.dto.RecipeSummaryDto; // (复用之前的 DTO)
import com.chefbrain.modules.recipe.entity.Recipe;
import com.chefbrain.modules.recipe.service.RecipeService;
import com.chefbrain.security.utils.SecurityUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 模块三：智能推荐 (UC-REC) (核心)
 * @author Anyang
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/recommend")
public class RecommendController {

    @Autowired
    private RecipeService recipeService;

    /**
     * 4.1 获取“为你推荐” (个性化)
     * GET /api/v1/recommend/personalized
     */
    @GetMapping("/personalized")
    public R<List<RecipeSummaryDto>> getPersonalizedRecommendations(
            @RequestParam(defaultValue = "20") int size) {

        Long currentUserId = SecurityUtils.getCurrentUserId();
        log.info("收到用户 {} 的个性化推荐 (UC-REC-01) 请求...", currentUserId);

        // 1. (核心) 调用 Service
        List<Recipe> recipes = recipeService.findPersonalizedRecipes(currentUserId, size);

        if (recipes.isEmpty()) {
            log.info("用户 {} 的个性化推荐结果为空 (可能向量未生成)", currentUserId);
        }

        // 2. 转换为 DTO (复用 5.2 搜索的 DTO)
        List<RecipeSummaryDto> dtos = recipes.stream()
                .map(RecipeSummaryDto::fromEntity)
                .collect(Collectors.toList());

        return R.success(dtos);
    }

    /**
     * 4.2 获取“相似菜谱”
     * GET /api/v1/recommend/similar/{recipeId}
     */
    @GetMapping("/similar/{recipeId}")
    public R<List<RecipeSummaryDto>> getSimilarRecipes(
            @PathVariable Long recipeId,
            @RequestParam(defaultValue = "5") int size) {

        log.info("收到 菜谱 ID: {} 的相似推荐 (UC-REC-02) 请求...", recipeId);

        // 1. (核心) 调用 Service
        List<Recipe> recipes = recipeService.findSimilarRecipes(recipeId, size);

        // 2. 转换为 DTO
        List<RecipeSummaryDto> dtos = recipes.stream()
                .map(RecipeSummaryDto::fromEntity)
                .collect(Collectors.toList());

        return R.success(dtos);
    }
}
