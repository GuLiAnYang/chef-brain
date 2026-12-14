package com.chefbrain.modules.auth.dto;

import lombok.Data;

/**
 * 登录请求 DTO
 * 对应 UC-USR-02
 * @author Anyang
 */
@Data
public class LoginDto {

    private String username;
    private String password;
}
