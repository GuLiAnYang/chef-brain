package com.chefbrain.modules.interaction.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chefbrain.modules.interaction.dto.AdminReviewDto;

/**
 * 后台管理 (UC-ADM-03) 评论管理服务接口
 * @author Anyang
 */
public interface AdminReviewService {

    /**
     * (Admin) 分页获取所有评论
     * @param page 分页请求
     * @param scoreLessThan (!!) 1. 新增：分数过滤
     * @return 分页结果
     */
    Page<AdminReviewDto> listReviews(Page<AdminReviewDto> page, Integer scoreLessThan);

    /**
     * (Admin) 删除指定ID的评论
     * @param reviewId 评论ID
     */
    void deleteReview(Long reviewId);
}
