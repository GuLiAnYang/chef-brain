package com.chefbrain.modules.recipe.dto;

import com.chefbrain.modules.recipe.entity.Recipe;
import lombok.Data;

/**
 * (Admin) 创建新菜谱的 DTO
 * 对应 5.1 POST /api/v1/admin/recipes
 * @author Anyang
 */
@Data
public class CreateRecipeDto {
    private String name;
    private String description;
    private String ingredients;
    private String steps;
    private String taste;
    private String cover;

    /**
     * 辅助方法：将 DTO 转换为 实体
     */
    public Recipe toEntity() {
        Recipe recipe = new Recipe();
        recipe.setName(this.name);
        recipe.setDescription(this.description);
        recipe.setIngredients(this.ingredients);
        recipe.setSteps(this.steps);
        recipe.setTaste(this.taste);
        recipe.setCover(this.cover);
        return recipe;
    }
}
