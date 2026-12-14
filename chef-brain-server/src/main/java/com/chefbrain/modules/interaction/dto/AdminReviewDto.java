package com.chefbrain.modules.interaction.dto;

import lombok.Data;
import java.time.OffsetDateTime;

/**
 * 后台管理 (UC-ADM-03) 评论管理 DTO
 * 用于 JOIN 查询 recipe_review, sys_user, recipe
 * @author Anyang
 */
@Data
public class AdminReviewDto {

    // 1.  recipe_review 表
    private Long reviewId;
    private Integer score;
    private String comment;
    private OffsetDateTime createTime;

    // 2.  sys_user 表
    private Long userId;
    private String username;

    // 3.  recipe 表
    private Long recipeId;
    private String recipeName;
}
