package com.chefbrain.modules.profile.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.chefbrain.modules.dashboard.dto.LabelCountDto; // (!!) 1. 导入
import com.chefbrain.modules.profile.entity.UserPreference;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select; // (!!) 2. 导入

import java.util.List; // (!!) 3. 导入

/**
 * 用户偏好画像表 (user_preference) 的 MyBatis-Plus Mapper
 * (对应 UserPreference.java 实体)
 * @author Anyang
 */
@Mapper
public interface UserPreferenceMapper extends BaseMapper<UserPreference> {

    /**
     * (!!) 4. 新增：(Admin) 统计口味偏好
     * (PostgreSQL specific: unnest)
     */
    @Select("""
        SELECT
            unnest(tastes) AS name,
            COUNT(*) AS count
        FROM
            user_preference
        WHERE
            tastes IS NOT NULL AND array_length(tastes, 1) > 0
        GROUP BY
            name
        ORDER BY
            count DESC
    """)
    List<LabelCountDto> getTasteStats();

    /**
     * (!!) 5. 新增：(Admin) 统计健康目标
     */
    @Select("""
        SELECT
            health_goal AS name,
            COUNT(*) AS count
        FROM
            user_preference
        WHERE
            health_goal IS NOT NULL AND health_goal != '' AND health_goal != '无特定目标'
        GROUP BY
            name
        ORDER BY
            count DESC
    """)
    List<LabelCountDto> getHealthGoalStats();
}
