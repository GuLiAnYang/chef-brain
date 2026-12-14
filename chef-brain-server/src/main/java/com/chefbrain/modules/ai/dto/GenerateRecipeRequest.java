package com.chefbrain.modules.ai.dto;

import lombok.Data;
import java.util.List;

/**
 * AI 菜谱生成 (冰箱有啥) 请求 DTO
 * @author Anyang
 */
@Data
public class GenerateRecipeRequest {

    // @NotEmpty
    private List<String> ingredients;
}
