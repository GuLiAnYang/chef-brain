package com.chefbrain.modules.dashboard.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * (Admin) 运营面板统计 DTO
 * 对应 UC-ADM
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStatsDto {

    private Long totalUsers;
    private Long totalRecipes;
    private Long totalReviews;

    // 异常评论 (e.g., score < 3)
    private Long totalBadReviews;
}
