package com.chefbrain.modules.interaction.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.chefbrain.common.exception.ResourceNotFoundException;
import com.chefbrain.modules.interaction.dto.FavoriteResponseDto;
import com.chefbrain.modules.interaction.dto.ReviewRequestDto;
import com.chefbrain.modules.interaction.entity.RecipeReview;
import com.chefbrain.modules.interaction.entity.UserRecipeFavorite;
import com.chefbrain.modules.interaction.mapper.RecipeReviewMapper;
import com.chefbrain.modules.interaction.mapper.UserRecipeFavoriteMapper;
import com.chefbrain.modules.interaction.service.InteractionService;
import com.chefbrain.modules.recipe.entity.Recipe;
import com.chefbrain.modules.recipe.service.RecipeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author Anyang
 * @version 1.0.0
 * @date 2025/11/09 07:11:22
 * @description 互动服务实现类
 */
@Slf4j
@Service
public class InteractionServiceImpl implements InteractionService {

    @Autowired
    private UserRecipeFavoriteMapper favoriteMapper;

    @Autowired
    private RecipeReviewMapper reviewMapper;

    @Autowired
    private RecipeService recipeService;

    /**
     * 检查菜谱是否存在，如果不存在则抛出 404
     */
    private void checkRecipeExists(Long recipeId) {
        Recipe recipe = recipeService.getById(recipeId);
        if (recipe == null) {
            log.warn("[Interaction] 失败: 菜谱未找到 (404), ID: {}", recipeId);
            throw new ResourceNotFoundException("操作失败: 菜谱未找到 (ID: " + recipeId + ")");
        }
    }

    @Override
    @Transactional
    public FavoriteResponseDto toggleFavorite(Long userId, Long recipeId) {
        // 1. 校验菜谱是否存在
        checkRecipeExists(recipeId);

        // 2. 构建查询条件
        LambdaQueryWrapper<UserRecipeFavorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserRecipeFavorite::getUserId, userId)
               .eq(UserRecipeFavorite::getRecipeId, recipeId);

        // 3. 检查是否已收藏
        UserRecipeFavorite existingFavorite = favoriteMapper.selectOne(wrapper);

        if (existingFavorite != null) {
            // 4.1 已收藏 -> 执行取消收藏
            favoriteMapper.delete(wrapper);
            log.info("用户 {} 取消收藏菜谱 {}", userId, recipeId);
            return new FavoriteResponseDto(false); // (Controller 会包装 message)
        } else {
            // 4.2 未收藏 -> 执行收藏
            UserRecipeFavorite newFavorite = new UserRecipeFavorite(
                    userId,
                    recipeId,
                    OffsetDateTime.now() // (MyMetaObjectHandler 也会处理 createTime)
            );
            favoriteMapper.insert(newFavorite);
            log.info("用户 {} 成功收藏菜谱 {}", userId, recipeId);
            return new FavoriteResponseDto(true); // (Controller 会包装 message)
        }
    }

    @Override
    @Transactional
    public void addReview(Long userId, Long recipeId, ReviewRequestDto requestDto) {
        // 1. 校验菜谱是否存在
        checkRecipeExists(recipeId);

        // 2. 校验是否已评论 (根据 init.sql 中的 UNIQUE (recipe_id, user_id))
        LambdaQueryWrapper<RecipeReview> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RecipeReview::getUserId, userId)
               .eq(RecipeReview::getRecipeId, recipeId);

        if (reviewMapper.exists(wrapper)) {
            log.warn("[Interaction] 评论失败 (400): 用户 {} 已评论过菜谱 {}", userId, recipeId);
            throw new IllegalArgumentException("您已经评论过此菜谱，不能重复提交");
        }

        // 3. (校验 DTO - 简单校验)
        if (requestDto.getScore() < 1 || requestDto.getScore() > 10) {
            throw new IllegalArgumentException("评分必须在 1 到 10 之间");
        }

        // 4. 创建新评论
        RecipeReview newReview = new RecipeReview();
        newReview.setUserId(userId);
        newReview.setRecipeId(recipeId);
        newReview.setScore(requestDto.getScore());
        newReview.setComment(requestDto.getComment());
        newReview.setCreateTime(OffsetDateTime.now()); // (MyMetaObjectHandler 也会处理 createTime)

        reviewMapper.insert(newReview);
        log.info("用户 {} 成功评论菜谱 {} (评分: {})", userId, recipeId, requestDto.getScore());

        // (未来扩展：评论成功后，可以异步触发更新该菜谱的平均分)
    }
    /**
     * 实现获取 ID 集合
     */
    @Override
    public Set<Long> getFavoriteRecipeIds(Long userId) {
        log.debug("[State] Service: 正在获取用户 {} 的所有收藏 ID", userId);

        LambdaQueryWrapper<UserRecipeFavorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserRecipeFavorite::getUserId, userId);

        // 查询数据库，映射为 ID Set
        List<UserRecipeFavorite> favorites = favoriteMapper.selectList(wrapper);

        return favorites.stream()
                .map(UserRecipeFavorite::getRecipeId)
                .collect(Collectors.toSet());
    }
}
