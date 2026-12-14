package com.chefbrain.modules.recipe.service;

import com.chefbrain.modules.recipe.entity.Recipe;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.embedding.EmbeddingClient;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 菜谱 AI 服务
 * 职责：(核心) 异步调用 EmbeddingClient 更新菜谱向量
 * @author Anyang
 */
@Slf4j
@Service
public class RecipeAIService {

    @Autowired
    private EmbeddingClient embeddingClient;

    // 解决循环依赖：
    // RecipeService 依赖 RecipeAIService (用于异步触发)
    // RecipeAIService 依赖 RecipeService (用于更新向量)
    // 使用 @Lazy 延迟注入 RecipeService
    @Autowired
    @Lazy
    private RecipeService recipeService;

    /**
     * (核心) 异步生成并保存菜谱向量
     */
    @Async
    public void generateAndSaveRecipeVectorAsync(Long recipeId, Recipe recipe) {
        log.info("[Async-AI] 开始为新菜谱 {} (ID: {}) 生成向量...", recipe.getName(), recipeId);

        try {
            // 1. (AI) 构造用于 Embedding 的文本
            String recipeText = buildRecipeText(recipe);
            log.debug("[Async-AI] 菜谱 {} 的 Embedding 文本: {}", recipeId, recipeText);

            // 2. (AI) 调用 Spring AI EmbeddingClient (Ollama)
            List<Double> vector = embeddingClient.embed(recipeText);
            log.info("[Async-AI] 菜谱 {} 向量化成功，维度: {}", recipeId, vector.size());

            // 3. (DB) 将新向量更新回数据库
            // 必须重新获取实体，因为传入的 recipe 对象可能已脱离会话
            Recipe recipeToUpdate = recipeService.getById(recipeId);
            if (recipeToUpdate == null) {
                log.error("[Async-AI] 严重错误：在更新向量时未找到 菜谱 ID: {}", recipeId);
                return;
            }

            recipeToUpdate.setRecipeVector(vector); // 设置新向量
            recipeService.updateById(recipeToUpdate); // (这里会再次触发 updateTime 的自动填充)

            log.info("[Async-AI] 菜谱 {} (ID: {}) 的向量已成功存入 PGVector", recipe.getName(), recipeId);

        } catch (Exception e) {
            log.error("[Async-AI] 异步更新菜谱 {} (ID: {}) 向量时发生严重错误:", recipe.getName(), recipeId, e);
        }
    }

    /**
     * 辅助方法：将菜谱关键信息组合成单一文本
     */
    private String buildRecipeText(Recipe recipe) {
        //ingredients 和 steps 字段目前是 String，未来如果改为 JSON，解析方式会不同
        return String.format(
                "菜谱名称: %s。 口味: %s。 描述: %s。 主要食材: %s。 步骤: %s。",
                recipe.getName(),
                recipe.getTaste(),
                recipe.getDescription(),
                recipe.getIngredients(),
                recipe.getSteps()
        );
    }
}
