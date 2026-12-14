package com.chefbrain.modules.user.dto;

import lombok.Data;

/**
 * (Admin) 后台管理 - 更新用户 请求 DTO
 * @author Anyang
 */
@Data
public class AdminUserUpdateDto {

    // (未来可加 @NotBlank)
    private String role; // e.g., "ROLE_USER" or "ROLE_ADMIN"

    // (未来可加 @NotNull @Min(0) @Max(1))
    private Integer status; // e.g., 0 (正常) or 1 (禁用)
}
