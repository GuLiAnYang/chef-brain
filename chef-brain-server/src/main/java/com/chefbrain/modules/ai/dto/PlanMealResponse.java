package com.chefbrain.modules.ai.dto;

import lombok.Data;
import java.util.List;

/**
 * AI 膳食规划 响应 DTO
 * 由 BeanOutputParser 解析
 * @author Anyang
 */
@Data
public class PlanMealResponse {

    /**
     * 规划列表
     */
    private List<MealInPlan> plan;
}
