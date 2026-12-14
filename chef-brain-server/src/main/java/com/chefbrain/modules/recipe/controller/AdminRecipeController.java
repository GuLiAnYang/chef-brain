package com.chefbrain.modules.recipe.controller;

// (!!) 导入所需类
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chefbrain.modules.recipe.dto.AdminRecipeDto; // (!!) 确保 DTO 导入

import com.chefbrain.common.domain.R;
import com.chefbrain.modules.recipe.dto.CreateRecipeDto;
import com.chefbrain.modules.recipe.dto.RecipeDetailDto;
import com.chefbrain.modules.recipe.entity.Recipe;
import com.chefbrain.modules.recipe.service.RecipeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List; // 导入 List

/**
 * 模块四/七：菜谱库 (后台管理)
 * @author Anyang
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/admin/recipes")
public class AdminRecipeController {

    @Autowired
    private RecipeService recipeService;

    /**
     * (Admin) 分页获取菜谱列表 (支持名称搜索)
     * GET /api/v1/admin/recipes
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public R<Page<AdminRecipeDto>> listRecipes(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) String name
    ) {

        log.info("收到 (Admin) 分页获取菜谱请求: page={}, size={}, name={}", page, size, name);
        Page<Recipe> pageRequest = new Page<>(page, size);

        Page<AdminRecipeDto> resultPage = recipeService.listAdminRecipes(pageRequest, name);

        return R.success(resultPage);
    }


    /**
     * (后台) 新增单个菜谱 (同步保存 + 异步向量化)
     * POST /api/v1/admin/recipes
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED) // (单个创建) 对应 201 Created
    public R<RecipeDetailDto> createRecipe(@RequestBody CreateRecipeDto createDto) { // 1. 接收单个 DTO
        log.info("收到 (Admin) 新增单个菜谱请求: {}", createDto.getName());

        // 1. DTO 转换为 实体
        Recipe recipe = createDto.toEntity();

        // 2. (核心) 调用 Service (包含校验 + 同步保存 + 异步触发 AI)
        Recipe createdRecipe = recipeService.createRecipeWithVectorization(recipe);

        log.info("菜谱 {} (ID: {}) 已创建，AI 向量化已异步触发",
                createdRecipe.getName(), createdRecipe.getRecipeId());

        // 3. 返回 201 和新创建的实体 DTO
        return R.success("创建成功", RecipeDetailDto.fromEntity(createdRecipe));
    }

    /**
     * (后台) 批量新增菜谱
     * POST /api/v1/admin/recipes/batch
     */
    @PostMapping("/batch") // 2. 使用 /batch 路径
    @ResponseStatus(HttpStatus.OK) // (批量创建) 对应 200 OK
    @PreAuthorize("hasRole('ADMIN')")
    public R<String> createBatchRecipes( // 3. 接收一个 List
                                         @RequestBody List<CreateRecipeDto> createDtoList
    ) {
        log.info("收到 (Admin) 批量新增菜谱请求，数量: {}", createDtoList.size());

        int successCount = 0;
        int failCount = 0;

        // 4. 循环处理列表
        for (CreateRecipeDto createDto : createDtoList) {
            try {
                Recipe recipe = createDto.toEntity();
                recipeService.createRecipeWithVectorization(recipe);
                successCount++;
            } catch (IllegalArgumentException e) {
                // (如果因为 "名称已存在" 而失败)
                log.warn("跳过已存在的菜谱: {}", e.getMessage());
                failCount++;
            } catch (Exception e) {
                // (处理其他意外错误)
                log.error("批量创建菜谱 {} 时失败", createDto.getName(), e);
                failCount++;
            }
        }

        // 5. 返回一个汇总的成功响应
        String message = String.format("批量创建完成: 成功 %d, 失败/跳过 %d", successCount, failCount);
        log.info(message);
        return R.success(message);
    }
    /**
     * 新增 PUT (编辑) 端点
     * (Admin) 更新菜谱
     * PUT /api/v1/admin/recipes/{recipeId}
     */
    @PutMapping("/{recipeId}")
    @PreAuthorize("hasRole('ADMIN')")
    public R<RecipeDetailDto> updateRecipe(
            @PathVariable Long recipeId,
            @RequestBody CreateRecipeDto updateDto // (复用 DTO)
    ) {
        log.info("收到 (Admin) 更新菜谱请求, ID: {}", recipeId);

        // (调用新的 Service 方法，它包含异步向量化)
        Recipe updatedRecipe = recipeService.updateRecipeWithVectorization(recipeId, updateDto);

        // (前端期望返回更新后的对象)
        return R.success("更新成功", RecipeDetailDto.fromEntity(updatedRecipe));
    }

    /**
     * DELETE (删除) 端点
     * (Admin) 删除菜谱
     * DELETE /api/v1/admin/recipes/{recipeId}
     */
    @DeleteMapping("/{recipeId}")
    @PreAuthorize("hasRole('ADMIN')")
    public R<Void> deleteRecipe(@PathVariable Long recipeId) {
        log.info("收到 (Admin) 删除菜谱请求, ID: {}", recipeId);

        recipeService.deleteRecipe(recipeId);

        return R.success("删除成功");
    }
}
