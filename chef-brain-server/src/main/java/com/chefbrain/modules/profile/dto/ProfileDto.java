package com.chefbrain.modules.profile.dto;

import com.chefbrain.modules.profile.entity.UserPreference;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 用户偏好 DTO (UC-PRF)
 * 对应接口 3.1 和 3.2
 * @author Anyang
 */
@Data
@NoArgsConstructor
public class ProfileDto {

    /**
     * 饮食禁忌 (e.g., "海鲜", "香菜")
     *
     */
    private List<String> taboos;

    /**
     * 口味偏好 (e.g., "辣", "酸")
     *
     */
    private List<String> tastes;

    /**
     * 健康目标 (e.g., "减脂")
     *
     */
    private String healthGoal;

    /**
     * 辅助方法：从实体创建 DTO
     */
    public static ProfileDto fromEntity(UserPreference entity) {
        ProfileDto dto = new ProfileDto();
        dto.setTaboos(entity.getTaboos());
        dto.setTastes(entity.getTastes());
        dto.setHealthGoal(entity.getHealthGoal());
        return dto;
    }
}
