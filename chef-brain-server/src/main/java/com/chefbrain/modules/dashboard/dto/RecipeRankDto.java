package com.chefbrain.modules.dashboard.dto;

import lombok.Data;

/**
 * (Admin) 菜谱排行榜 DTO
 * @author Anyang
 */
@Data
public class RecipeRankDto {
    private Long recipeId;
    private String name;
    private Long count;
}
