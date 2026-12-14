
package com.chefbrain.modules.interaction.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 收藏/取消收藏 响应 DTO
 * 对应 7.1 POST /api/v1/interactions/favorite/{recipeId}
 * @author Anyang
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FavoriteResponseDto {
    private Boolean isFavorite;
}
