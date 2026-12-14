package com.chefbrain.modules.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.chefbrain.modules.dashboard.dto.DailyStatsDto;
import com.chefbrain.modules.user.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 用户表 (sys_user) 的 MyBatis-Plus Mapper 接口
 * (对应 User.java 实体)
 * @author Anyang
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

    /**
     * (!!) 4. 新增：(Admin) 获取过去7天的用户注册统计
     * (PostgreSQL 特定语法)
     */
    @Select("""
        SELECT
            TO_CHAR(days.day, 'YYYY-MM-DD') AS date,
            COUNT(u.user_id) AS count
        FROM
            generate_series(
                CURRENT_DATE - INTERVAL '6 days',
                CURRENT_DATE,
                INTERVAL '1 day'
            ) AS days(day)
        LEFT JOIN
            sys_user u ON DATE_TRUNC('day', u.create_time) = days.day
        GROUP BY
            days.day
        ORDER BY
            days.day ASC
    """)
    List<DailyStatsDto> getDailyUserRegistrationStats();
}
