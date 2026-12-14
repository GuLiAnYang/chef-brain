package com.chefbrain.modules.recipe.dto;

import com.chefbrain.modules.recipe.entity.Recipe;
import lombok.Data;
import java.time.OffsetDateTime;

/**
 * (Admin) 菜谱管理列表 DTO
 * 对应前端 src/api/admin.ts -> AdminRecipeDto
 * @author Anyang
 */
@Data
public class AdminRecipeDto {
    private Long recipeId;
    private String name;
    private String taste;
    private OffsetDateTime createTime;
    private OffsetDateTime updateTime;

    public static AdminRecipeDto fromEntity(Recipe entity) {
        if (entity == null) return null;
        AdminRecipeDto dto = new AdminRecipeDto();
        dto.setRecipeId(entity.getRecipeId());
        dto.setName(entity.getName());
        dto.setTaste(entity.getTaste());
        dto.setCreateTime(entity.getCreateTime());
        dto.setUpdateTime(entity.getUpdateTime());
        return dto;
    }
}
