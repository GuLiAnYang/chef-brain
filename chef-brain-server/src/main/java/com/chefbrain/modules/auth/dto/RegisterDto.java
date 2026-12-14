package com.chefbrain.modules.auth.dto;

import lombok.Data;
// 添加 spring-boot-starter-validation 来启用
// import jakarta.validation.constraints.Email;
// import jakarta.validation.constraints.NotBlank;
// import jakarta.validation.constraints.Size;

/**
 * 注册请求 DTO
 * 对应 UC-USR-01
 * @author Anyang
 */
@Data
public class RegisterDto {

    // @NotBlank(message = "用户名不能为空")
    // @Size(min = 3, max = 20, message = "用户名长度必须在3-20之间")
    private String username;

    // @NotBlank(message = "密码不能为空")
    // @Size(min = 6, max = 30, message = "密码长度必须在6-30之间")
    private String password;

    // @NotBlank(message = "邮箱不能为空")
    // @Email(message = "邮箱格式不正确")
    private String email;
}
