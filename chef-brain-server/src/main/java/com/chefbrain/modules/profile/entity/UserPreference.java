package com.chefbrain.modules.profile.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.chefbrain.config.StringListTypeHandler;
import com.chefbrain.config.VectorTypeHandler;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZonedDateTime;
import java.util.List;

/**
 * 用户偏好画像表
 * 对应 user_preference 表
 * @author Anyang
 */
@Data
@TableName(value = "user_preference", autoResultMap = true)
public class UserPreference implements Serializable {

    @TableId(value = "preference_id", type = IdType.AUTO)
    private Long preferenceId;

    // 关联 sys_user 表
    private Long userId;

    /**
     * 饮食禁忌 (e.g., "海鲜", "香菜")
     * 需要 MybatisTypeHandler (List<String> -> text[])
     */
    @TableField(typeHandler = StringListTypeHandler.class) // <-- 指定 Handler
    private List<String> taboos;
    /**
     * 口味偏好 (e.g., "辣", "酸")
     * 需要 MybatisTypeHandler (List<String> -> text[])
     */
    @TableField(typeHandler = StringListTypeHandler.class) // <-- 指定 Handler
    private List<String> tastes;
    /**
     * 健康目标 (e.g., "减脂")
     */
    private String healthGoal;
    /**
     * 核心：用户画像向量
     * (由偏好文本 Embedding 后生成)
     * 需要 MybatisTypeHandler (List<Double> -> vector)
     */
    @TableField(typeHandler = VectorTypeHandler.class)
    private List<Double> preferenceVector;

    private OffsetDateTime updateTime;
}
