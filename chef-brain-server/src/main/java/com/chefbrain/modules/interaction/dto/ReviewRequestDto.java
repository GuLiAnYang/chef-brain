
package com.chefbrain.modules.interaction.dto;

import lombok.Data;

/**
 * 发表评论/评分 请求 DTO
 * 对应 7.2 POST /api/v1/interactions/review/{recipeId}
 * @author Anyang
 */
@Data
public class ReviewRequestDto {

    // @NotNull
    // @Min(1) @Max(10)
    private Integer score;

    // @Size(max = 200)
    private String comment;
}
