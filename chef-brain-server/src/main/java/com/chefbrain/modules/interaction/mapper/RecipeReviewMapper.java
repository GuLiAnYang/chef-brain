package com.chefbrain.modules.interaction.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chefbrain.modules.interaction.dto.AdminReviewDto;
import com.chefbrain.modules.interaction.entity.RecipeReview;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param; // (!!) 1. 导入 Param
import org.apache.ibatis.annotations.Select;

/**
 * @author Anyang
 * @version 1.0.0
 * @date 2025/11/09 07:11:54
 * @description
 */
@Mapper
public interface RecipeReviewMapper extends BaseMapper<RecipeReview> {

    /**
     * (!!) 2. (Admin) 联合查询评论（分页）
     * (!!) V2 修改：移除 @Select 注解，迁移到 RecipeReviewMapper.xml 以支持动态 SQL
     */
    Page<AdminReviewDto> selectAdminReviewPage(
            Page<AdminReviewDto> page,
            @Param("scoreLessThan") Integer scoreLessThan // (!!) 3. 添加动态参数
    );

    /**
     * (!!) 4. 新增：(Admin) 统计低分评论 (< 3)
     */
    @Select("SELECT COUNT(*) FROM recipe_review WHERE score < 3")
    Long countBadReviews();
}
