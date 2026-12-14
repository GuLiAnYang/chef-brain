package com.chefbrain.modules.ai.controller;

import com.chefbrain.common.domain.R;
import com.chefbrain.modules.ai.dto.*;
import com.chefbrain.modules.ai.service.AiAssistantService;
import com.chefbrain.security.utils.SecurityUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 模块五：Spring AI 智能助手
 * @author Anyang
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/ai")
public class AiController {

    @Autowired
    private AiAssistantService aiAssistantService;


    /**
     * AI 膳食规划
     * POST /api/v1/ai/plan-meal
     */
    @PostMapping("/plan-meal")
    public R<PlanMealResponse> planMeal(@RequestBody PlanMealRequest request) {
        log.info("收到 AI 膳食规划请求: {} 天, {}",
                request.getDays(),
                request.getTypes());

        PlanMealResponse response = aiAssistantService.planMeals(request);

        return R.success(response);
    }
    /**
     * AI 烹饪问答 (RAG)
     * POST /api/v1/ai/ask
     */
    @PostMapping("/ask")
    public R<AskResponse> askRAG(@RequestBody AskRequest request) {
        log.info("收到 AI 烹饪问答 RAG 请求...");

        AskResponse response = aiAssistantService.generateRAGAnswer(request);

        return R.success(response);
    }
    /**
     * “冰箱有啥”菜谱生成
     * POST /api/v1/ai/generate-recipe
     */
    @PostMapping("/generate-recipe")
    public R<GeneratedRecipeResponse> generateRecipe(
            @RequestBody GenerateRecipeRequest request) {

        log.info("收到 AI 菜谱生成请求，食材: {}", request.getIngredients());

        GeneratedRecipeResponse response =
                aiAssistantService.generateRecipeFromIngredients(request.getIngredients());

        return R.success(response);
    }

    /**
     * 保存 AI 膳食规划
     * 将 AI 返回的结果覆盖到用户的周餐桌计划
     * POST /api/v1/ai/plan-meal/save
     */
    @PostMapping("/plan-meal/save")
    public R<Void> saveAiPlanToMealPlan(@RequestBody PlanMealResponse aiPlan) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        log.info("收到用户 {} 保存 AI 膳食规划的请求...", currentUserId);

        aiAssistantService.saveAiPlanToUserMealPlan(currentUserId, aiPlan);

        return R.success("AI 规划已成功覆盖到您的周餐桌计划");
    }
}
