package com.chefbrain.modules.recipe.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.chefbrain.modules.recipe.entity.Recipe;
import com.pgvector.PGvector; // <-- 1. 导入 PGVector
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 菜谱表 (recipe) 的 MyBatis-Plus Mapper
 * @author Anyang
 */
@Mapper
public interface RecipeMapper extends BaseMapper<Recipe> {

    /**
     * (核心) PGVector 向量相似度查询
     * (对应 UC-REC-01 和 UC-REC-02)
     *
     * @param vector    查询的
     * @param excludeId 需要排除的 ID (例如查询相似菜谱时，排除自身)
     * @param limit     返回数量
     * @return 菜谱列表
     */
    @Select(
            "SELECT * FROM recipe " +
                    "WHERE recipe_id != #{excludeId} " + // 排除自身
                    "AND recipe_vector IS NOT NULL " +   // 确保向量已生成
                    "ORDER BY recipe_vector <-> #{vector} " + // <-> 是 PGVector 的余弦相似度操作符
                    "LIMIT #{limit}"
    )
    List<Recipe> findNearestNeighbors(
            @Param("vector") PGvector vector,
            @Param("excludeId") Long excludeId,
            @Param("limit") int limit
    );

    /**
     * 动态获取数据库中所有不重复的 'taste'
     */
    @Select("SELECT DISTINCT taste FROM recipe WHERE taste IS NOT NULL AND taste != '' ORDER BY taste")
    List<String> selectDistinctTastes();
}
