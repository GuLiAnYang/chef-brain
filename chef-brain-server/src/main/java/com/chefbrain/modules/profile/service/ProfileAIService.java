package com.chefbrain.modules.profile.service;

import com.chefbrain.modules.profile.entity.UserPreference;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.embedding.EmbeddingClient;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 个性化画像 AI 服务
 * 异步调用 EmbeddingClient 更新用户画像向量
 * @author Anyang
 */
@Slf4j
@Service
public class ProfileAIService {

    @Autowired
    private EmbeddingClient embeddingClient;

    @Autowired
    private UserPreferenceService userPreferenceService;

    /**
     * (核心) 异步更新用户画像向量
     * 对应 UC-PRF-01 后台触发
     */
    @Async
    public void updateProfileVectorAsync(Long userId, UserPreference preference) {
        log.info("[Async-AI] 开始为用户 {} 更新画像向量...", userId);

        try {
            // 1. (AI) 构造用于 Embedding 的文本
            String preferenceText = buildPreferenceText(preference);
            if (preferenceText.isEmpty()) {
                log.warn("[Async-AI] 用户 {} 的偏好均为空，跳过向量化", userId);
                // (如果需要，可以在此将向量设置为 null)
                // preference.setPreferenceVector(null);
                return;
            }

            log.debug("[Async-AI] 用户 {} 的偏好文本: {}", userId, preferenceText);

            // 2. (AI) 调用 Spring AI EmbeddingClient (Ollama)
            List<Double> vector = embeddingClient.embed(preferenceText);

            log.info("[Async-AI] 用户 {} 向量化成功，维度: {}", userId, vector.size());

            // 3. (DB) 将新向量更新回数据库
            // (注意：这里必须使用 getOrCreate，因为 preference 对象可能已脱离会话)
            UserPreference prefToUpdate = userPreferenceService.getOrCreateByUserId(userId);
            prefToUpdate.setPreferenceVector(vector);
            prefToUpdate.setUpdateTime(OffsetDateTime.now());
            userPreferenceService.updateById(prefToUpdate);

            log.info("[Async-AI] 用户 {} 的画像向量已成功存入 PGVector", userId);

        } catch (Exception e) {
            log.error("[Async-AI] 异步更新用户 {} 画像向量时发生严重错误:", userId, e);
        }
    }

    /**
     * 辅助方法：将偏好组合成单一文本，用于 Embedding
     *
     */
    private String buildPreferenceText(UserPreference preference) {
        StringBuilder sb = new StringBuilder();

        if (preference.getHealthGoal() != null && !preference.getHealthGoal().isEmpty()) {
            sb.append("健康目标: ").append(preference.getHealthGoal()).append("。 ");
        }
        if (preference.getTastes() != null && !preference.getTastes().isEmpty()) {
            sb.append("口味偏好: ").append(String.join(", ", preference.getTastes())).append("。 ");
        }
        if (preference.getTaboos() != null && !preference.getTaboos().isEmpty()) {
            sb.append("饮食禁忌: ").append(String.join(", ", preference.getTaboos())).append("。 ");
        }
        return sb.toString().trim();
    }
}
