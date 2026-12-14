package com.chefbrain.modules.recipe.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.chefbrain.modules.recipe.dto.AdminRecipeDto;
import com.chefbrain.modules.recipe.dto.CreateRecipeDto;
import com.chefbrain.modules.recipe.entity.Recipe;
import com.pgvector.PGvector;

import java.util.List; // <-- 导入

/**
 * 菜谱服务接口 (UC-LIB / UC-ADM)
 * @author Anyang
 */
public interface RecipeService extends IService<Recipe> {

    Recipe createRecipeWithVectorization(Recipe recipe);

    /**
     * (核心) 4.2 获取“相似菜谱”
     *
     * @param recipeId 当前菜谱ID
     * @param limit    数量
     * @return 相似的菜谱列表
     */
    List<Recipe> findSimilarRecipes(Long recipeId, int limit);

    /**
     * (核心) 4.1 获取“为你推荐”
     *
     * @param userId 当前用户ID
     * @param limit  数量
     * @return 个性化推荐的菜谱列表
     */
    List<Recipe> findPersonalizedRecipes(Long userId, int limit);

    /**
     * (核心 RAG 检索) 根据向量查询菜谱
     * @param vector 目标向量
     * @param limit 数量
     * @return 菜谱列表
     */
    List<Recipe> findRecipesByVector(PGvector vector, int limit);

    /**
     * (核心) 5.2 & UC-LIB-02 关键词搜索与多维筛选
     *
     * @param keyword 关键词 (匹配 name 或 ingredients)
     * @param taste   口味 (精确匹配 taste)
     * @return 菜谱列表
     */
    List<Recipe> searchRecipes(String keyword, String taste);

    /**
     * 获取所有唯一的口味标签
     * @return 字符串列表
     */
    List<String> getDistinctTastes();

    /**
     * (Admin) 分页获取菜谱列表 (用于后台管理)
     * @param pageRequest 分页请求
     * @return 包含 AdminRecipeDto 的分页结果
     */
    Page<AdminRecipeDto> listAdminRecipes(Page<Recipe> pageRequest);

    /**
     * (Admin) 分页获取菜谱列表 (用于后台管理)
     * @param pageRequest 分页请求
     * @param name (可选) 菜谱名称，用于模糊搜索
     * @return 包含 AdminRecipeDto 的分页结果
     */
    Page<AdminRecipeDto> listAdminRecipes(Page<Recipe> pageRequest, String name);

    /**
     * (!!) 2. 新增：(Admin) 更新菜谱
     * (复用 CreateRecipeDto，因为字段相同)
     *
     * @param recipeId 要更新的菜谱ID
     * @param updateDto 包含新数据的 DTO
     * @return 更新后的 Recipe 实体 (将触发异步向量化)
     */
    Recipe updateRecipeWithVectorization(Long recipeId, CreateRecipeDto updateDto);

    /**
     * (!!) 3. 新增：(Admin) 删除菜谱
     *
     * @param recipeId 要删除的菜谱ID
     */
    void deleteRecipe(Long recipeId);
}
