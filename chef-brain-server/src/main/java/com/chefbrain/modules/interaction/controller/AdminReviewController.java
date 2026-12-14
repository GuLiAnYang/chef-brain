package com.chefbrain.modules.interaction.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chefbrain.common.domain.R;
import com.chefbrain.modules.interaction.dto.AdminReviewDto;
import com.chefbrain.modules.interaction.service.AdminReviewService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * @author Anyang
 * @version 1.0.0
 * @date 2025/11/09 07:11:21
 * @description 后台管理 (UC-ADM 评论管理)
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/admin/reviews")
@PreAuthorize("hasRole('ADMIN')")
public class AdminReviewController {

    @Autowired
    private AdminReviewService adminReviewService;

    /**
     * (Admin) 分页获取所有评论
     * GET /api/v1/admin/reviews
     */
    @GetMapping
    public R<Page<AdminReviewDto>> listAllReviews(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) Integer scoreLessThan // (!!) 1. 新增参数
    ) {

        log.info("收到 (Admin) 分页获取评论 (UC-ADM-03) 请求: page={}, size={}, scoreLessThan={}",
            page, size, scoreLessThan);
        Page<AdminReviewDto> pageRequest = new Page<>(page, size);

        Page<AdminReviewDto> resultPage = adminReviewService.listReviews(pageRequest, scoreLessThan);

        return R.success(resultPage);
    }

    /**
     * (Admin) 删除指定评论
     * DELETE /api/v1/admin/reviews/{reviewId}
     */
    @DeleteMapping("/{reviewId}")
    public R<Void> deleteReview(@PathVariable Long reviewId) {
        log.info("收到 (Admin) 删除评论 (UC-ADM-03) 请求, ID: {}", reviewId);

        adminReviewService.deleteReview(reviewId);

        return R.success("评论删除成功");
    }
}
