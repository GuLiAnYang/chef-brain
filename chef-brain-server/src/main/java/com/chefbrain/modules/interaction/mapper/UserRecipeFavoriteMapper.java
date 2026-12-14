package com.chefbrain.modules.interaction.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.chefbrain.modules.dashboard.dto.RecipeRankDto; // (!!) 1. 导入
import com.chefbrain.modules.interaction.entity.UserRecipeFavorite;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select; // (!!) 2. 导入

import java.util.List; // (!!) 3. 导入

@Mapper
public interface UserRecipeFavoriteMapper extends BaseMapper<UserRecipeFavorite> {

    /**
     * (!!) 4. 新增：(Admin) 菜谱收藏排行榜 Top 5
     */
    @Select("""
        SELECT
            r.recipe_id,
            r.name,
            COUNT(f.recipe_id) AS count
        FROM
            user_recipe_favorite f
        JOIN
            recipe r ON f.recipe_id = r.recipe_id
        GROUP BY
            r.recipe_id, r.name
        ORDER BY
            count DESC
        LIMIT 5
    """)
    List<RecipeRankDto> getTopFavoritedRecipes();
}
