package com.chefbrain.modules.tools.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.chefbrain.modules.dashboard.dto.RecipeRankDto; // (!!) 1. 导入
import com.chefbrain.modules.tools.entity.UserShoppingListRecipe;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select; // (!!) 2. 导入

import java.util.List; // (!!) 3. 导入

/**
 * @author Anyang
 * @version 1.0.0
 * @date 2025/11/09 08:11:50
 * @description
 */
@Mapper
public interface UserShoppingListRecipeMapper extends BaseMapper<UserShoppingListRecipe> {

    /**
     * (!!) 4. 新增：(Admin) 菜谱待购清单排行榜 Top 5
     */
    @Select("""
        SELECT
            r.recipe_id,
            r.name,
            COUNT(s.recipe_id) AS count
        FROM
            user_shopping_list_recipe s
        JOIN
            recipe r ON s.recipe_id = r.recipe_id
        GROUP BY
            r.recipe_id, r.name
        ORDER BY
            count DESC
        LIMIT 5
    """)
    List<RecipeRankDto> getTopShoppingListRecipes();
}
