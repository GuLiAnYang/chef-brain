package com.chefbrain.modules.user.dto;

import com.chefbrain.modules.user.entity.User;
import lombok.Data;

/**
 * (安全) 用户信息 DTO
 * 对应 2.3 GET /api/v1/users/me 响应
 * @author Anyang
 */
@Data
public class UserInfoDto {

    private Long userId;
    private String username;
    private String email;
    private String role; // (包含角色，便于前端控制显隐)

    public static UserInfoDto fromEntity(User user) {
        if (user == null) {
            return null;
        }
        UserInfoDto dto = new UserInfoDto();
        dto.setUserId(user.getUserId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setRole(user.getRole());
        return dto;
    }
}
