package com.chefbrain.modules.ai.dto;

import lombok.Data;
import java.util.List;

/**
 * AI 膳食规划 请求 DTO
 * 对应 6.3 POST /api/v1/ai/plan-meal
 * @author Anyang
 */
@Data
public class PlanMealRequest {

    // @NotNull
    private Integer days; // e.g., 7

    // @NotBlank
    private List<String> types; // e.g., ["lunch", "dinner"]
}
