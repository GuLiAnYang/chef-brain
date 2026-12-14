package com.chefbrain.modules.tools.dto;

import lombok.Data;

/**
 * 智能购物清单中的单项 (AI 解析结果)
 * 对应 8.2 接口响应 data: [ ... ]
 * @author Anyang
 */
@Data
public class ShoppingListItemDto {
    private String name; // e.g., "鸡蛋"
    private String amount; // e.g., "3个"
}
