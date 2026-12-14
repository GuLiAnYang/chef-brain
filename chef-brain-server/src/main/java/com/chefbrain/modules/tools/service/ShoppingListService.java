package com.chefbrain.modules.tools.service;

import com.chefbrain.modules.recipe.dto.RecipeSummaryDto;
import com.chefbrain.modules.tools.dto.ShoppingListItemDto;

import java.util.List;
import java.util.Set;

/**
 * (UC-TOOL-01) 智能购物清单服务接口
 * @author Anyang
 */
public interface ShoppingListService {

    /**
     * 8.1 添加菜谱到购物清单
     *
     * @param userId   当前用户ID
     * @param recipeId 要添加的菜谱ID
     */
    void addRecipeToShoppingList(Long userId, Long recipeId);
    /**
     * 8.2 获取并智能合并购物清单
     *
     * @param userId 当前用户ID
     * @return 智能合并后的食材列表
     */
    List<ShoppingListItemDto> getMergedShoppingList(Long userId);

    /**
     * (!!) 3. 新增：获取用户购物清单中的所有菜谱 ID
     * @param userId 当前用户ID
     * @return 菜谱 ID 集合
     */
    Set<Long> getShoppingListRecipeIds(Long userId);

    /**
     * (!!) 4. 新增：获取购物清单中的原始菜谱列表 (非 AI 合并)
     * @param userId 当前用户ID
     * @return 菜谱简报 DTO 列表
     */
    List<RecipeSummaryDto> getRawRecipesInList(Long userId);

    /**
     * (!!) 5. 新增：从购物清单中删除菜谱
     * @param userId 当前用户ID
     * @param recipeId 要删除的菜谱ID
     */
    void removeRecipeFromShoppingList(Long userId, Long recipeId);
}
