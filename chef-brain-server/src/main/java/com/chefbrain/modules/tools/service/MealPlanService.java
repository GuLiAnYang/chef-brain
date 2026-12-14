package com.chefbrain.modules.tools.service;

import com.chefbrain.modules.tools.dto.MealPlanDto;

/**
 * 周餐桌计划服务接口
 * @author Anyang
 */
public interface MealPlanService {

    /**
     * 8.3 更新周餐桌计划
     * (使用 "Upsert" 逻辑：如果不存在则创建，如果存在则更新)
     *
     * @param userId     当前用户ID
     * @param mealPlanDto 包含周一到周日计划的 DTO
     */
    void updateMealPlan(Long userId, MealPlanDto mealPlanDto);

    /**
     * (新增) 获取周餐桌计划
     *
     * @param userId 当前用户ID
     * @return 用户的餐桌计划 DTO
     */
    MealPlanDto getMealPlan(Long userId);
}
