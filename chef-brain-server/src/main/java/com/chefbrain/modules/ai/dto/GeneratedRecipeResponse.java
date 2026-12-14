package com.chefbrain.modules.ai.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * AI 菜谱生成 响应 DTO
 * 对应 6.2 成功响应 (data 字段)
 * 这是一个示例结构，Spring AI 默认返回 String，我们需要 Pojo Extractor)
 * @author Anyang
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GeneratedRecipeResponse {

    private String name; // e.g., "黄金西红柿蛋炒饭"
    private String time; // e.g., "15分钟"
    private List<String> steps;
}
