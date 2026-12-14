package com.chefbrain.modules.recipe.dto;

import com.chefbrain.modules.recipe.entity.Recipe;
import lombok.Data;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZonedDateTime;

/**
 * (Public) 菜谱详情 DTO
 * 对应 5.3 GET /api/v1/recipes/{recipeId}
 * @author Anyang
 */
@Data
public class RecipeDetailDto {
    private Long recipeId;
    private String name;
    private String description;
    private String ingredients;
    private String steps;
    private String taste;
    private String cover;
    private OffsetDateTime createTime;

    /**
     * 辅助方法：从 实体 创建 DTO
     */
    public static RecipeDetailDto fromEntity(Recipe entity) {
        RecipeDetailDto dto = new RecipeDetailDto();
        dto.setRecipeId(entity.getRecipeId());
        dto.setName(entity.getName());
        dto.setDescription(entity.getDescription());
        dto.setIngredients(entity.getIngredients());
        dto.setSteps(entity.getSteps());
        dto.setTaste(entity.getTaste());
        dto.setCover(entity.getCover());
        dto.setCreateTime(entity.getCreateTime());
        return dto;
    }
}
