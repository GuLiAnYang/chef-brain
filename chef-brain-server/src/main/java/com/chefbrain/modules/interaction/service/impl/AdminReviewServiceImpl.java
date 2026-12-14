package com.chefbrain.modules.interaction.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chefbrain.common.exception.ResourceNotFoundException;
import com.chefbrain.modules.interaction.dto.AdminReviewDto;
import com.chefbrain.modules.interaction.entity.RecipeReview;
import com.chefbrain.modules.interaction.mapper.RecipeReviewMapper;
import com.chefbrain.modules.interaction.service.AdminReviewService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author Anyang
 * @version 1.0.0
 * @date 2025/11/09 07:11:10
 * @description 后台管理 (UC-ADM-03 评论管理)
 */
@Slf4j
@Service
public class AdminReviewServiceImpl implements AdminReviewService {

    @Autowired
    private RecipeReviewMapper reviewMapper;

    @Override
    public Page<AdminReviewDto> listReviews(Page<AdminReviewDto> page, Integer scoreLessThan) {
        log.info("[Admin] Service: 正在分页查询评论 (Page: {}, Size: {}, Score<: {})",
            page.getCurrent(), page.getSize(), scoreLessThan);

        // 调用 Mapper 中的 XML 动态 SQL 方法
        return reviewMapper.selectAdminReviewPage(page, scoreLessThan);
    }

    @Override
    public void deleteReview(Long reviewId) {
        log.info("[Admin] Service: 正在删除评论 ID: {}", reviewId);

        // 1. (校验 404) 检查评论是否存在
        RecipeReview review = reviewMapper.selectById(reviewId);
        if (review == null) {
            log.warn("[Admin] 删除失败: 未找到评论 (404), ID: {}", reviewId);
            throw new ResourceNotFoundException("删除失败: 评论未找到 (ID: " + reviewId + ")");
        }

        // 2. 执行删除
        reviewMapper.deleteById(reviewId);
        log.info("[Admin] Service: 成功删除评论 ID: {}", reviewId);
    }
}
