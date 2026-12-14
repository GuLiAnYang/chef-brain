package com.chefbrain.modules.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 登录响应 DTO
 * (返回 JWT Token)
 * @author Anyang
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponseDto {

    private String token;
}
