package com.chefbrain.modules.interaction.service;

import com.chefbrain.modules.interaction.dto.FavoriteResponseDto;
import com.chefbrain.modules.interaction.dto.ReviewRequestDto;

import java.util.Set;

/**
 * 用户互动服务接口 (UC-LIB)
 * @author Anyang
 */
public interface InteractionService {

    /**
     * 7.1 收藏或取消收藏菜谱 (Toggle)
     *
     * @param userId   当前用户ID
     * @param recipeId 菜谱ID
     * @return 包含最新收藏状态和消息的 DTO
     */
    FavoriteResponseDto toggleFavorite(Long userId, Long recipeId);

    /**
     * 7.2 发表评论/评分
     *
     * @param userId      当前用户ID
     * @param recipeId    菜谱ID
     * @param requestDto 评论内容
     */
    void addReview(Long userId, Long recipeId, ReviewRequestDto requestDto);

    /**
     * 获取用户收藏的所有菜谱 ID
     * @param userId 当前用户ID
     * @return 菜谱 ID 集合
     */
    Set<Long> getFavoriteRecipeIds(Long userId);
}
