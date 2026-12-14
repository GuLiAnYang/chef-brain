package com.chefbrain.modules.tools.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.chefbrain.config.JsonbTypeHandler; // (!! 确保导入 V2 !!)
import lombok.Data;

import java.io.Serializable;
import java.time.OffsetDateTime;
import java.util.Map;

/**
 * @author Anyang
 * @version 1.0.0
 * @date 2025/11/09 08:11:25
 * @description
 */
@Data
@TableName(value = "user_meal_plan", autoResultMap = true)
public class UserMealPlan implements Serializable {

    @TableId(value = "user_id")
    private Long userId;

    @TableField(value = "plan_data", typeHandler = JsonbTypeHandler.class)
    private Map<String, Object> planData;

    private OffsetDateTime updateTime;
}
