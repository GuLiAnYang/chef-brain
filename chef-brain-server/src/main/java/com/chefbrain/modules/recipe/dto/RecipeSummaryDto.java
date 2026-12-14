package com.chefbrain.modules.recipe.dto;

import com.chefbrain.modules.recipe.entity.Recipe;
import lombok.Data;

/**
 * (Public) 菜谱简报 DTO (用于列表)
 * 对应 5.2 GET /api/v1/recipes/search
 * @author Anyang
 */
@Data
public class RecipeSummaryDto {
    private Long recipeId;
    private String name;
    private String cover;

    public static RecipeSummaryDto fromEntity(Recipe entity) {
        RecipeSummaryDto dto = new RecipeSummaryDto();
        dto.setRecipeId(entity.getRecipeId());
        dto.setName(entity.getName());
        dto.setCover(entity.getCover());
        return dto;
    }
}
