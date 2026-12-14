
package com.chefbrain.modules.tools.controller;

import com.chefbrain.common.domain.R;
import com.chefbrain.modules.tools.dto.MealPlanDto;
import com.chefbrain.modules.tools.service.MealPlanService;
import com.chefbrain.security.utils.SecurityUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 模块六：辅助工具 (UC-TOOL-02) 周餐桌计划
 * @author Anyang
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/tools/meal-plan")
public class MealPlanController {

    @Autowired
    private MealPlanService mealPlanService;

    /**
     * 8.3 更新周餐桌计划
     * PUT /api/v1/tools/meal-plan
     */
    @PutMapping
    public R<Void> updateMealPlan(@RequestBody MealPlanDto mealPlanDto) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        log.info("收到用户 {} 更新餐桌计划 (UC-TOOL-02) 的请求...", currentUserId);

        // 1. (核心) 调用 Service
        mealPlanService.updateMealPlan(currentUserId, mealPlanDto);

        // 2. 返回《接口文档》 规定的成功响应
        return R.success("餐桌计划已更新");
    }

    /**
     * 获取周餐桌计划
     * GET /api/v1/tools/meal-plan
     */
    @GetMapping
    public R<MealPlanDto> getMealPlan() {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        log.info("收到用户 {} 获取餐桌计划 (UC-TOOL-02) 的请求...", currentUserId);

        // 1. (核心) 调用 Service
        MealPlanDto mealPlan = mealPlanService.getMealPlan(currentUserId);

        // 2. 返回 200 和数据
        return R.success(mealPlan);
    }
}
