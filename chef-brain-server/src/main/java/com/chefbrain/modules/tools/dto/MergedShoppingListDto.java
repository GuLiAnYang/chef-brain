package com.chefbrain.modules.tools.dto;

import lombok.Data;
import java.util.List;

/**
 * AI BeanOutputParser 的包装器
 * (因为 BeanOutputParser 处理根为列表的 JSON 不稳定)
 * @author Anyang
 */
@Data
public class MergedShoppingListDto {

    private List<ShoppingListItemDto> items;
}
