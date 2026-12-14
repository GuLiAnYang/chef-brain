package com.chefbrain.modules.user.dto;

import lombok.Data;
// import jakarta.validation.constraints.NotBlank;
// import jakarta.validation.constraints.Size;

/**
 * (User) 个人中心 - 修改密码 DTO
 * V2 修改：移除了 oldPassword
 * @author Anyang
 */
@Data
public class UpdatePasswordDto {

    // @NotBlank(message = "新密码不能为空")
    // @Size(min = 6, max = 30, message = "密码长度必须在6-30之间")
    private String newPassword;
}
