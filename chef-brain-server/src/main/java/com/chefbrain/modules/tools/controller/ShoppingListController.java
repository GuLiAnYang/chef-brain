package com.chefbrain.modules.tools.controller;

import com.chefbrain.common.domain.R;
import com.chefbrain.modules.recipe.dto.RecipeSummaryDto;
import com.chefbrain.modules.tools.dto.ShoppingListItemDto;
import com.chefbrain.modules.tools.service.ShoppingListService;
import com.chefbrain.security.utils.SecurityUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

/**
 * 模块六：辅助工具 (UC-TOOL-01) 智能购物清单
 * @author Anyang
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/tools/shopping-list")
public class ShoppingListController {

    @Autowired
    private ShoppingListService shoppingListService;

    /**
     * 8.1 添加菜谱到购物清单
     * POST /api/v1/tools/shopping-list/add/{recipeId}
     */
    @PostMapping("/add/{recipeId}")
    public R<Void> addRecipeToShoppingList(@PathVariable Long recipeId) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        log.info("收到用户 {} 添加菜谱到购物清单 (UC-TOOL-01) 的请求, 菜谱 ID: {}",
            currentUserId, recipeId);

        // 1. (核心) 调用 Service
        shoppingListService.addRecipeToShoppingList(currentUserId, recipeId);

        // 2. 返回《接口文档》 规定的成功响应
        return R.success("已添加");
    }

    /**
     * 8.2 获取智能合并的购物清单
     * GET /api/v1/tools/shopping-list
     */
    @GetMapping
    public R<List<ShoppingListItemDto>> getShoppingList() {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        log.info("收到用户 {} 获取智能合并购物清单 (UC-TOOL-01) 的请求...", currentUserId);

        // 1. (核心) 调用 Service
        List<ShoppingListItemDto> mergedList = shoppingListService.getMergedShoppingList(currentUserId);

        // 2. 返回《接口文档》 规定的成功响应
        return R.success(mergedList);
    }

    /**
     * 3. 获取购物清单中的 *原始菜谱* 列表
     * GET /api/v1/tools/shopping-list/recipes
     */
    @GetMapping("/recipes")
    public R<List<RecipeSummaryDto>> getRawRecipesInList() {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        log.info("收到用户 {} 获取 *原始* 购物清单菜谱的请求...", currentUserId);
        List<RecipeSummaryDto> recipeList = shoppingListService.getRawRecipesInList(currentUserId);
        return R.success(recipeList);
    }

    /**
     *  4.获取购物清单中的 *菜谱 ID 集合* (用于状态同步)
     * GET /api/v1/tools/shopping-list/ids
     */
    @GetMapping("/ids")
    public R<Set<Long>> getShoppingListIds() {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        log.info("收到用户 {} 获取购物清单 *ID 状态* 的请求", currentUserId);
        Set<Long> ids = shoppingListService.getShoppingListRecipeIds(currentUserId);
        return R.success(ids);
    }

    /**
     *  5.从购物清单中删除菜谱
     * DELETE /api/v1/tools/shopping-list/{recipeId}
     */
    @DeleteMapping("/{recipeId}")
    public R<Void> removeRecipeFromShoppingList(@PathVariable Long recipeId) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        log.info("收到用户 {} *删除* 购物清单菜谱 (UC-TOOL-01) 的请求, 菜谱 ID: {}",
                currentUserId, recipeId);

        shoppingListService.removeRecipeFromShoppingList(currentUserId, recipeId);

        return R.success("已从清单中移除");
    }
}
