package com.chefbrain.modules.interaction.controller;

import com.chefbrain.common.domain.R;
import com.chefbrain.modules.interaction.dto.FavoriteResponseDto;
import com.chefbrain.modules.interaction.dto.ReviewRequestDto;
import com.chefbrain.modules.interaction.service.InteractionService;
import com.chefbrain.security.utils.SecurityUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

/**
 * 模块六：用户互动 (UC-LIB)
 * (对应 springboot骨架.txt 中的 interaction 模块)
 * @author Anyang
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/interactions")
public class InteractionController {

    @Autowired
    private InteractionService interactionService;

    /**
     * 7.1 收藏/取消收藏菜谱
     * POST /api/v1/interactions/favorite/{recipeId}
     */
    @PostMapping("/favorite/{recipeId}")
    public R<FavoriteResponseDto> toggleFavorite(@PathVariable Long recipeId) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        log.info("收到用户 {} 的收藏/取消收藏 (UC-LIB-04) 请求, 菜谱 ID: {}", currentUserId, recipeId);

        // 1. (核心) 调用 Service
        FavoriteResponseDto responseDto = interactionService.toggleFavorite(currentUserId, recipeId);

        // 2. 根据《接口文档》返回 200 和自定义消息
        String message = responseDto.getIsFavorite() ? "收藏成功" : "取消收藏成功";

        return R.success(message, responseDto);
    }

    /**
     * 7.2 发表评论/评分
     * POST /api/v1/interactions/review/{recipeId}
     */
    @PostMapping("/review/{recipeId}")
    @ResponseStatus(HttpStatus.CREATED)
    public R<Void> addReview(@PathVariable Long recipeId,
                             @RequestBody ReviewRequestDto requestDto) {

        Long currentUserId = SecurityUtils.getCurrentUserId();
        log.info("收到用户 {} 的评论 (UC-LIB-03) 请求, 菜谱 ID: {}, 评分: {}",
            currentUserId, recipeId, requestDto.getScore());

        // 1. (核心) 调用 Service
        interactionService.addReview(currentUserId, recipeId, requestDto);

        // 2. 返回《接口文档》 规定的 201 响应
        return R.success("评论成功");
    }

    /**
     * 获取用户收藏 ID 状态
     * GET /api/v1/interactions/favorites/ids
     */
    @GetMapping("/favorites/ids")
    public R<Set<Long>> getFavoriteIds() {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        log.info("收到用户 {} 获取收藏状态 ID 列表的请求", currentUserId);

        Set<Long> ids = interactionService.getFavoriteRecipeIds(currentUserId);

        return R.success(ids);
    }
}
