package com.chefbrain.modules.auth.controller;

import com.chefbrain.common.domain.R;
import com.chefbrain.modules.auth.dto.LoginDto;
import com.chefbrain.modules.auth.dto.LoginResponseDto;
import com.chefbrain.modules.auth.dto.RegisterDto;
import com.chefbrain.modules.auth.service.AuthService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 模块一：用户与认证 (UC-USR)
 * (对应 springboot骨架.txt 中的 auth 模块)
 * @author Anyang
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    /**
     * 2.1 用户注册
     * POST /api/v1/auth/register
     */
    @PostMapping("/register")
    public R<Void> register(@RequestBody RegisterDto registerDto) {
        // (注意：如果启用了 Validation，这里应添加 @Valid 注解)
        log.info("收到注册请求: {}", registerDto.getUsername());

        authService.register(registerDto);

        return R.success("注册成功");
    }

    /**
     * 2.2 用户登录
     * POST /api/v1/auth/login
     */
    @PostMapping("/login")
    public R<LoginResponseDto> login(@RequestBody LoginDto loginDto) {
        log.info("收到登录请求: {}", loginDto.getUsername());

        LoginResponseDto loginResponse = authService.login(loginDto);

        return R.success("登录成功", loginResponse);
    }
}
