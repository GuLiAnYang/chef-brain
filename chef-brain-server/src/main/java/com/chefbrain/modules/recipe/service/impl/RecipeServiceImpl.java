package com.chefbrain.modules.recipe.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chefbrain.common.exception.ResourceNotFoundException;
import com.chefbrain.modules.profile.entity.UserPreference; // <-- 导入
import com.chefbrain.modules.profile.service.UserPreferenceService; // <-- 导入
import com.chefbrain.modules.recipe.dto.AdminRecipeDto;
import com.chefbrain.modules.recipe.dto.CreateRecipeDto;
import com.chefbrain.modules.recipe.entity.Recipe;
import com.chefbrain.modules.recipe.mapper.RecipeMapper;
import com.chefbrain.modules.recipe.service.RecipeAIService;
import com.chefbrain.modules.recipe.service.RecipeService;
// (!!) 1. 导入 FileStorageService
import com.chefbrain.modules.file.FileStorageService;
import com.pgvector.PGvector; // <-- 导入
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZonedDateTime;
import java.util.Collections; // <-- 导入
import java.util.List; // <-- 导入
import java.util.Objects; // (!!) 2. 导入 Objects

/**
 * @author Anyang
 * @version 1.0.0
 * @date 2025/11/09 07:11:22
 * @description 菜谱服务实现类
 */
@Slf4j
@Service
public class RecipeServiceImpl extends ServiceImpl<RecipeMapper, Recipe> implements RecipeService {

    // 定义默认封面 URL
    private static final String DEFAULT_COVER_URL = "http://localhost:9000/chef-brain/20ee136d-9240-4335-b360-294505d88974.png";

    @Autowired
    private RecipeAIService recipeAIService;

    @Autowired
    private UserPreferenceService userPreferenceService;

    @Autowired
    private FileStorageService fileStorageService;

    @Override
    @Transactional
    public Recipe createRecipeWithVectorization(Recipe recipe) {
        LambdaQueryWrapper<Recipe> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Recipe::getName, recipe.getName());

        // 使用 count() 来执行查询
        if (this.count(queryWrapper) > 0) {
            // 抛出异常，GlobalExceptionHandler 会捕获并返回 400
            throw new IllegalArgumentException("菜谱名称 '" + recipe.getName() + "' 已存在");
        }

        log.info("开始创建新菜谱 (同步): {}", recipe.getName());
        recipe.setCreateTime(OffsetDateTime.now());

        // (!!) 2. 检查并设置默认封面
        if (Strings.isBlank(recipe.getCover())) {
            recipe.setCover(DEFAULT_COVER_URL);
            log.debug("菜谱 {} 封面为空，已设置为默认封面", recipe.getName());
        }

        // 2. (数据库校验) save() 方法现在受到数据库 UNIQUE 约束的保护
        boolean saved = this.save(recipe);
        if (!saved) {
            log.error("同步保存菜谱 {} 失败", recipe.getName());
            throw new RuntimeException("创建菜谱时数据库保存失败");
        }
        log.info("菜谱 {} 同步保存成功, ID: {}", recipe.getName(), recipe.getRecipeId());
        recipeAIService.generateAndSaveRecipeVectorAsync(recipe.getRecipeId(), recipe);
        return recipe;
    }


    /**
     * (核心) 实现 4.2 获取“相似菜谱”
     */
    @Override
    public List<Recipe> findSimilarRecipes(Long recipeId, int limit) {
        log.info("开始为菜谱 ID: {} 查找 {} 个相似菜谱...", recipeId, limit);

        // 1. 获取当前菜谱的向量
        Recipe targetRecipe = this.getById(recipeId);
        if (targetRecipe == null) {
            log.warn("未找到 菜谱 ID: {}", recipeId);
            return Collections.emptyList();
        }
        if (targetRecipe.getRecipeVector() == null) {
            log.warn("菜谱 ID: {} 的向量尚未生成，无法查找相似", recipeId);
            return Collections.emptyList();
        }

        // 2. 转换向量格式
        PGvector pgVector = convertToPGvector(targetRecipe.getRecipeVector());

        // 3. (核心) 调用 Mapper 执行向量搜索
        return this.baseMapper.findNearestNeighbors(pgVector, recipeId, limit);
    }

    /**
     * (核心) 实现 4.1 获取“为你推荐”
     */
    @Override
    public List<Recipe> findPersonalizedRecipes(Long userId, int limit) {
        log.info("开始为用户 ID: {} 查找 {} 个性化推荐...", userId, limit);

        // 1. 获取用户的画像向量
        UserPreference preference = userPreferenceService.getOrCreateByUserId(userId);
        if (preference.getPreferenceVector() == null) {
            log.warn("用户 ID: {} 的画像向量尚未生成，无法进行个性化推荐", userId);
            // (未来可以返回热门菜谱作为兜底)
            return Collections.emptyList();
        }

        // 2. 转换向量格式
        PGvector pgVector = convertToPGvector(preference.getPreferenceVector());

        // 3. (核心) 调用 Mapper 执行向量搜索
        //    (excludeId = -1L，表示不排除任何菜谱)
        return this.baseMapper.findNearestNeighbors(pgVector, -1L, limit);
    }

    /**
     * 辅助方法：将 List<Double> 转换为 PGvector 对象
     */
    private PGvector convertToPGvector(List<Double> vectorList) {
        float[] vecArray = new float[vectorList.size()];
        for (int j = 0; j < vectorList.size(); j++) {
            vecArray[j] = vectorList.get(j).floatValue();
        }
        return new PGvector(vecArray);
    }

    @Override
    public List<Recipe> findRecipesByVector(PGvector vector, int limit) {
        log.debug("[RAG-Service] 正在通过向量检索 {} 个菜谱", limit);

        // (excludeId = -1L，表示不排除任何菜谱)
        return this.baseMapper.findNearestNeighbors(vector, -1L, limit);
    }

    @Override
    public List<Recipe> searchRecipes(String keyword, String taste) {
        log.info("[Search] 开始复合查询: keyword={}, taste={}", keyword, taste);

        LambdaQueryWrapper<Recipe> queryWrapper = new LambdaQueryWrapper<>();

        // 1. (动态 SQL) 如果 taste 参数存在，添加 "AND taste = ?"
        if (Strings.isNotBlank(taste)) {
            queryWrapper.eq(Recipe::getTaste, taste);
        }

        // 2. (动态 SQL) 如果 keyword 参数存在，添加 "AND (name LIKE ? OR ingredients LIKE ?)"
        if (Strings.isNotBlank(keyword)) {
            queryWrapper.and(wrapper ->
                    wrapper.like(Recipe::getName, keyword)
                            .or()
                            .like(Recipe::getIngredients, keyword)
            );
        }

        // (如果 keyword 和 taste 都为 null, queryWrapper 为空, 将查询所有菜谱)

        return this.list(queryWrapper);
    }

    @Override
    public List<String> getDistinctTastes() {
        log.info("[Meta] 正在查询所有唯一的菜谱口味...");
        // (BaseMapper 即 RecipeMapper)
        return this.baseMapper.selectDistinctTastes();
    }

    /**
     * (Admin) 分页获取菜谱列表
     */
    @Override
    public Page<AdminRecipeDto> listAdminRecipes(Page<Recipe> pageRequest) {
        log.info("[Admin-Recipe] Service: 正在分页查询菜谱 (Page: {}, Size: {})",
                pageRequest.getCurrent(), pageRequest.getSize());

        // 1. (!!) 执行基础分页查询 (MyBatis-Plus 自动处理)
        Page<Recipe> recipePage = this.page(pageRequest);

        // 2. (!!) 转换为 AdminRecipeDto (脱敏，并匹配前端)
        Page<AdminRecipeDto> dtoPage = (Page<AdminRecipeDto>) recipePage.convert(AdminRecipeDto::fromEntity);

        return dtoPage;
    }

    /**
     * (Admin) 分页获取菜谱列表
     */
    @Override
    public Page<AdminRecipeDto> listAdminRecipes(Page<Recipe> pageRequest, String name) {
        log.info("[Admin-Recipe] Service: 正在分页查询菜谱 (Page: {}, Size: {}, Name: {})",
                pageRequest.getCurrent(), pageRequest.getSize(), name);

        // (!!) 1. 创建查询条件
        LambdaQueryWrapper<Recipe> queryWrapper = new LambdaQueryWrapper<>();

        // (!!) 2. (动态 SQL) 如果 name 参数存在，添加 "AND name LIKE ?"
        if (Strings.isNotBlank(name)) {
            // 使用 LIKE 进行模糊查询
            queryWrapper.like(Recipe::getName, name);
        }

        // (!!) 3. 按创建时间倒序
        queryWrapper.orderByDesc(Recipe::getCreateTime);

        // 4. (!!) 执行分页查询 (MyBatis-Plus 自动处理)
        Page<Recipe> recipePage = this.page(pageRequest, queryWrapper);

        // 5. 转换为 AdminRecipeDto (脱敏，并匹配前端)
        Page<AdminRecipeDto> dtoPage = (Page<AdminRecipeDto>) recipePage.convert(AdminRecipeDto::fromEntity);

        return dtoPage;
    }

    /**
     * (Admin) 更新菜谱
     */
    @Override
    @Transactional
    public Recipe updateRecipeWithVectorization(Long recipeId, CreateRecipeDto updateDto) {
        log.info("[Admin-Recipe] Service: 正在更新菜谱 ID: {}", recipeId);

        // 1. 检查菜谱是否存在
        Recipe recipe = this.getById(recipeId);
        if (recipe == null) {
            log.warn("[Admin-Recipe] 更新失败 (404): 未找到菜谱 ID: {}", recipeId);
            throw new ResourceNotFoundException("更新失败：菜谱未找到 (ID: " + recipeId + ")");
        }

        // 4. 检查 Cover 是否被修改
        String oldCoverUrl = recipe.getCover();
        String newCoverUrl = updateDto.getCover();

        // (!!) 3. 检查并设置默认封面
        if (Strings.isBlank(newCoverUrl)) {
            newCoverUrl = DEFAULT_COVER_URL;
            log.debug("菜谱 {} 封面更新为空，已设置为默认封面", recipe.getName());
        }

        boolean coverIsUpdated = !Objects.equals(oldCoverUrl, newCoverUrl);

        // 2. 检查更新的名称是否与 *其他* 菜谱冲突
        if (!recipe.getName().equals(updateDto.getName())) {
            LambdaQueryWrapper<Recipe> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(Recipe::getName, updateDto.getName())
                    .ne(Recipe::getRecipeId, recipeId);
            if (this.count(queryWrapper) > 0) {
                throw new IllegalArgumentException("更新失败：菜谱名称 '" + updateDto.getName() + "' 已存在");
            }
        }

        // 3. 更新实体
        recipe.setName(updateDto.getName());
        recipe.setDescription(updateDto.getDescription());
        recipe.setIngredients(updateDto.getIngredients());
        recipe.setSteps(updateDto.getSteps());
        recipe.setTaste(updateDto.getTaste());
        recipe.setCover(newCoverUrl); // (!!) 使用 newCoverUrl
        recipe.setUpdateTime(OffsetDateTime.now());

        // 4. 同步保存到数据库
        this.updateById(recipe);
        log.info("[Admin-Recipe] Service: 菜谱 {} (ID: {}) 同步更新成功", recipe.getName(), recipeId);

        // 6.  如果封面被更新了，就删除旧的
        // (!!) 额外检查：不要删除默认封面
        if (coverIsUpdated && Strings.isNotBlank(oldCoverUrl) && !oldCoverUrl.equals(DEFAULT_COVER_URL)) {
            log.info("[Admin-Recipe] 封面已更新，正在删除 MinIO 中的旧文件: {}", oldCoverUrl);
            // 异步或同步删除。为简单起见，这里同步删除
            fileStorageService.deleteFile(oldCoverUrl);
        }

        // 5. (核心) 异步触发 AI 重新向量化
        // (因为食材、描述等可能已更改)
        recipeAIService.generateAndSaveRecipeVectorAsync(recipe.getRecipeId(), recipe);

        return recipe;
    }

    /**
     * ：(Admin) 删除菜谱
     */
    @Override
    @Transactional
    public void deleteRecipe(Long recipeId) {
        log.info("[Admin-Recipe] Service: 正在删除菜谱 ID: {}", recipeId);

        // 1. 检查菜谱是否存在
        Recipe recipe = this.getById(recipeId);
        if (recipe == null) {
            log.warn("[Admin-Recipe] 删除失败 (404): 未找到菜谱 ID: {}", recipeId);
            throw new ResourceNotFoundException("删除失败：菜谱未找到 (ID: " + recipeId + ")");
        }

        // (!!) 7. 获取封面 URL
        String coverUrl = recipe.getCover();

        // 2. 执行删除 (数据库)
        // (由于 init.sql 中设置了 ON DELETE CASCADE,
        //  相关的 recipe_review, user_recipe_favorite, user_shopping_list_recipe 记录会自动删除)
        boolean deleted = this.removeById(recipeId);

        if (deleted) {
            log.info("[Admin-Recipe] Service: 成功删除数据库菜谱 ID: {}", recipeId);

            // (!!) 8. [核心逻辑] 如果删除成功，并且存在封面，则删除 MinIO 中的文件
            if (Strings.isNotBlank(coverUrl) && !coverUrl.equals(DEFAULT_COVER_URL)) {
                log.info("[Admin-Recipe] 正在删除 MinIO 中的关联文件: {}", coverUrl);
                fileStorageService.deleteFile(coverUrl);
            }
            // (注：PGVector 向量存储在 recipe 表的 recipe_vector 列中，
            //  删除该行 (removeById) 会自动删除向量。)
        } else {
            log.warn("[Admin-Recipe] Service: 删除菜谱 {} 失败 (removeById 返回 false)", recipeId);
        }
    }
}
