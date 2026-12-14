package com.chefbrain.modules.ai.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * AI 烹饪问答 (RAG) 请求 DTO
 * 对应 6.1 POST /api/v1/ai/ask
 * @author Anyang
 */
@Data
@NoArgsConstructor
public class AskRequest {
    private String question;
}
