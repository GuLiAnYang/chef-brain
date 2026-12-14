package com.chefbrain.modules.user.dto;

import com.chefbrain.modules.user.entity.User;
import lombok.Data;
import java.time.OffsetDateTime;

/**
 * 后台管理 - 用户列表 响应 DTO
 * @author Anyang
 */
@Data
public class AdminUserDto {

    private Long userId;
    private String username;
    private String email;
    private String role;
    private Integer status;
    private OffsetDateTime createTime;
    private OffsetDateTime updateTime;

    public static AdminUserDto fromEntity(User user) {
        if (user == null) return null;
        AdminUserDto dto = new AdminUserDto();
        dto.setUserId(user.getUserId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setRole(user.getRole());
        dto.setStatus(user.getStatus());
        dto.setCreateTime(user.getCreateTime());
        dto.setUpdateTime(user.getUpdateTime());
        return dto;
    }
}
