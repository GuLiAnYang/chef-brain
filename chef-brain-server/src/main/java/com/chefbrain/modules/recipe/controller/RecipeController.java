package com.chefbrain.modules.recipe.controller;

import com.chefbrain.common.domain.R;
import com.chefbrain.common.exception.ResourceNotFoundException;
import com.chefbrain.modules.recipe.dto.RecipeDetailDto;
import com.chefbrain.modules.recipe.dto.RecipeSummaryDto;
import com.chefbrain.modules.recipe.entity.Recipe;
import com.chefbrain.modules.recipe.service.RecipeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 模块四：菜谱库 (前台 UC-LIB)
 * @author Anyang
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/recipes")
public class RecipeController {

    @Autowired
    private RecipeService recipeService;

    /**
     * 5.2 (前台) 关键词搜索与多维筛选
     * GET /api/v1/recipes/search
     * (UC-LIB-01: 关键词搜索)
     * (UC-LIB-02: 多维筛选 - 已合并)
     */
    @GetMapping("/search")
    public R<List<RecipeSummaryDto>> searchRecipes(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String taste
    ) {
        log.info("收到菜谱搜索 (UC-LIB-01/02) 请求: keyword={}, taste={}", keyword, taste);

        List<Recipe> recipes = recipeService.searchRecipes(keyword, taste);

        // 4. 转换为 Summary DTO
        List<RecipeSummaryDto> dtos = recipes.stream()
                .map(RecipeSummaryDto::fromEntity)
                .collect(Collectors.toList());

        return R.success(dtos);
    }

    /**
     * 5.3 (前台) 获取菜谱详情
     * GET /api/v1/recipes/{recipeId}
     */
    @GetMapping("/{recipeId}")
    public R<RecipeDetailDto> getRecipeById(@PathVariable Long recipeId) {
        log.info("收到获取菜谱详情请求, ID: {}", recipeId);

        Recipe recipe = recipeService.getById(recipeId);

        // (核心 404 处理)
        if (recipe == null) {
            log.warn("菜谱未找到 (404), ID: {}", recipeId);
            // 抛出异常，GlobalExceptionHandler 将处理
            throw new ResourceNotFoundException("菜谱未找到 (ID: " + recipeId + ")");
        }

        // 转换为 Detail DTO
        RecipeDetailDto dto = RecipeDetailDto.fromEntity(recipe);
        return R.success(dto);
    }

    /**
     * 获取所有唯一的口味，用于前端筛选器
     * GET /api/v1/recipes/tastes
     */
    @GetMapping("/tastes")
    public R<List<String>> getTastes() {
        log.info("收到获取所有唯一口味 (Meta) 的请求...");
        List<String> tastes = recipeService.getDistinctTastes();
        return R.success(tastes);
    }
}
