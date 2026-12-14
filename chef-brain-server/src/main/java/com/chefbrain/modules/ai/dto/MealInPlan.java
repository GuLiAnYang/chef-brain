package com.chefbrain.modules.ai.dto;

import lombok.Data;

/**
 * 膳食规划中的单日餐品
 * (供 PlanMealResponse 嵌套使用)
 * @author Anyang
 */
@Data
public class MealInPlan {
    private Integer day; // e.g., 1


    private String type; // e.g., "午餐" or "晚餐"

    private String meal; // e.g., "鸡胸肉沙拉" (必须是系统中已存在的菜谱名)
}
