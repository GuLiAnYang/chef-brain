package com.chefbrain.modules.ai.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * AI 烹饪问答 (RAG) 响应 DTO
 * 对应 6.1 成功响应 (data 字段)
 * @author Anyang
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AskResponse {
    private String answer;
}
