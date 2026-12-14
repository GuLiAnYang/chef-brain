package com.chefbrain.modules.tools.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.chefbrain.common.exception.ResourceNotFoundException;
import com.chefbrain.modules.ai.service.AiAssistantService;
import com.chefbrain.modules.recipe.dto.RecipeSummaryDto;
import com.chefbrain.modules.recipe.entity.Recipe;
import com.chefbrain.modules.recipe.service.RecipeService;
import com.chefbrain.modules.tools.dto.ShoppingListItemDto;
import com.chefbrain.modules.tools.entity.UserShoppingListRecipe;
import com.chefbrain.modules.tools.mapper.UserShoppingListRecipeMapper;
import com.chefbrain.modules.tools.service.ShoppingListService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author Anyang
 * @version 1.0.0
 * @date 2025/11/09 08:11:59
 * @description
 */
@Slf4j
@Service
public class ShoppingListServiceImpl implements ShoppingListService {

    @Autowired
    private UserShoppingListRecipeMapper shoppingListMapper;

    @Autowired
    private RecipeService recipeService;

    @Autowired
    private AiAssistantService aiAssistantService;
    @Override
    @Transactional
    public void addRecipeToShoppingList(Long userId, Long recipeId) {
        log.info("[Tools-Shop] 用户 {} 请求添加菜谱 {} 到购物清单...", userId, recipeId);

        // 1. (校验 404) 检查菜谱是否存在
        Recipe recipe = recipeService.getById(recipeId);
        if (recipe == null) {
            log.warn("[Tools-Shop] 添加失败: 菜谱未找到 (404), ID: {}", recipeId);
            throw new ResourceNotFoundException("添加失败: 菜谱未找到 (ID: " + recipeId + ")");
        }

        // 2. (校验 400) 检查是否已在清单中 (复合主键)
        LambdaQueryWrapper<UserShoppingListRecipe> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserShoppingListRecipe::getUserId, userId)
                .eq(UserShoppingListRecipe::getRecipeId, recipeId);

        if (shoppingListMapper.exists(wrapper)) {
            log.warn("[Tools-Shop] 添加失败: 菜谱 {} 已在用户 {} 的清单中", recipeId, userId);
            throw new IllegalArgumentException("该菜谱已在您的购物清单中");
        }

        // 3. 执行添加
        UserShoppingListRecipe item = new UserShoppingListRecipe(
                userId,
                recipeId,
                OffsetDateTime.now()
        );

        shoppingListMapper.insert(item);
        log.info("[Tools-Shop] 用户 {} 成功添加菜谱 {}", userId, recipeId);
    }
    @Override
    public List<ShoppingListItemDto> getMergedShoppingList(Long userId) {
        log.info("[Tools-Shop] 用户 {} 请求获取智能合并购物清单...", userId);

        // 1. 查找用户清单中的所有 菜谱ID
        LambdaQueryWrapper<UserShoppingListRecipe> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserShoppingListRecipe::getUserId, userId);

        List<UserShoppingListRecipe> listRecipes = shoppingListMapper.selectList(wrapper);

        if (listRecipes.isEmpty()) {
            log.info("[Tools-Shop] 用户 {} 购物清单为空", userId);
            return Collections.emptyList();
        }

        // 2. 提取 菜谱ID 列表
        List<Long> recipeIds = listRecipes.stream()
                .map(UserShoppingListRecipe::getRecipeId)
                .toList();

        // 3. 批量查询菜谱实体
        List<Recipe> recipes = recipeService.listByIds(recipeIds);

        // 4. 提取所有非结构化的 "ingredients" 字符串
        List<String> ingredientStrings = recipes.stream()
                .map(Recipe::getIngredients)
                .collect(Collectors.toList());

        // 5. (核心) 调用 AI 服务进行智能合并
        return aiAssistantService.mergeIngredients(ingredientStrings);
    }

    /**
     * 3. 新增：实现获取 ID 集合
     */
    @Override
    public Set<Long> getShoppingListRecipeIds(Long userId) {
        log.debug("[State] Service: 正在获取用户 {} 的所有购物清单 ID", userId);

        LambdaQueryWrapper<UserShoppingListRecipe> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserShoppingListRecipe::getUserId, userId);

        List<UserShoppingListRecipe> items = shoppingListMapper.selectList(wrapper);

        return items.stream()
                .map(UserShoppingListRecipe::getRecipeId)
                .collect(Collectors.toSet());
    }

    /**
     * 4. 实现获取原始菜谱列表
     */
    @Override
    public List<RecipeSummaryDto> getRawRecipesInList(Long userId) {
        log.info("[Tools-Shop] 用户 {} 请求获取 *原始* 购物清单菜谱...", userId);

        // 1. 获取所有 ID
        Set<Long> recipeIds = this.getShoppingListRecipeIds(userId);

        if (recipeIds.isEmpty()) {
            return Collections.emptyList();
        }

        // 2. 批量查询菜谱
        List<Recipe> recipes = recipeService.listByIds(recipeIds);

        // 3. 转换为 DTO
        return recipes.stream()
                .map(RecipeSummaryDto::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * 5. 实现删除
     */
    @Override
    @Transactional
    public void removeRecipeFromShoppingList(Long userId, Long recipeId) {
        log.info("[Tools-Shop] 用户 {} 请求删除菜谱 {}...", userId, recipeId);

        // 使用复合主键删除
        LambdaQueryWrapper<UserShoppingListRecipe> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserShoppingListRecipe::getUserId, userId)
                .eq(UserShoppingListRecipe::getRecipeId, recipeId);

        int deletedRows = shoppingListMapper.delete(wrapper);

        if (deletedRows == 0) {
            log.warn("[Tools-Shop] 删除失败：菜谱 {} 不在用户 {} 的清单中", recipeId, userId);
            // (您可以选择抛出异常，但对于删除操作，静默失败通常也可接受)
            // throw new ResourceNotFoundException("删除失败：该菜谱不在您的购物清单中");
        } else {
            log.info("[Tools-Shop] 成功删除菜谱 {}", recipeId);
        }
    }
}
