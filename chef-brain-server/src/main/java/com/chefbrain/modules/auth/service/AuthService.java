package com.chefbrain.modules.auth.service;

import com.chefbrain.modules.auth.dto.LoginDto;
import com.chefbrain.modules.auth.dto.LoginResponseDto;
import com.chefbrain.modules.auth.dto.RegisterDto;
import com.chefbrain.modules.user.entity.User;
import com.chefbrain.modules.user.service.UserService;
import com.chefbrain.security.utils.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


/**
 * 认证服务 (UC-USR)
 * 处理注册 (UC-USR-01) 和登录 (UC-USR-02) 逻辑
 * @author Anyang
 */
@Slf4j
@Service
public class AuthService {

    @Autowired
    private UserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 2.1 用户注册 (UC-USR-01)
     */
    @Transactional
    public void register(RegisterDto registerDto) {
        log.info("开始处理注册请求，用户名: {}", registerDto.getUsername());

        // 1. 校验：用户是否已存在
        User existingUser = userService.findByUsername(registerDto.getUsername());
        if (existingUser != null) {
            log.warn("注册失败: 用户名 [{}] 已存在", registerDto.getUsername());
            // (GlobalExceptionHandler 会捕获这个异常并返回 400)
            throw new IllegalArgumentException("用户名 " + registerDto.getUsername() + " 已被注册");
        }

        // (!!) 2. 修复：校验邮箱是否已存在
        User existingEmail = userService.findByEmail(registerDto.getEmail());
        if (existingEmail != null) {
            log.warn("注册失败: 邮箱 [{}] 已存在", registerDto.getEmail());
            throw new IllegalArgumentException("邮箱 " + registerDto.getEmail() + " 已被注册");
        }

        // 2. 创建新用户实体
        User newUser = new User();
        newUser.setUsername(registerDto.getUsername());
        newUser.setEmail(registerDto.getEmail());

        // 3. (核心 NFR-02) 密码加密存储
        String encodedPassword = passwordEncoder.encode(registerDto.getPassword());
        newUser.setPassword(encodedPassword);


        // 4. 保存到数据库
        boolean saved = userService.save(newUser);
        if (!saved) {
            log.error("注册失败: 数据库保存用户 [{}] 时发生错误", registerDto.getUsername());
            throw new RuntimeException("注册失败，请稍后再试");
        }

        log.info("用户 [{}] 注册成功", registerDto.getUsername());
    }

    /**
     * 2.2 用户登录 (UC-USR-02)
     */
    public LoginResponseDto login(LoginDto loginDto) {
        log.info("开始处理登录请求，用户名: {}", loginDto.getUsername());

        // 1. 执行 Spring Security 认证
        //    这将触发 UserDetailsServiceImpl.loadUserByUsername()
        //    如果用户名或密码错误，将抛出 BadCredentialsException
        //    (该异常会被 GlobalExceptionHandler 捕获并返回 401)
        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginDto.getUsername(),
                            loginDto.getPassword()
                    )
            );
        } catch (BadCredentialsException e) {
            log.warn("登录失败: 用户名 [{}] 凭证错误 (BadCredentials)", loginDto.getUsername());
            // 抛出给 GlobalExceptionHandler 处理
            throw new BadCredentialsException("用户名或密码错误", e);
        }

        // 2. 认证成功，将认证信息存入 SecurityContext (虽然对于无状态JWT非必须，但是好习惯)
        SecurityContextHolder.getContext().setAuthentication(authentication);

        // 3. (核心) 生成 JWT Token
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String token = jwtUtil.generateToken(userDetails.getUsername());

        log.info("用户 [{}] 登录成功，已生成 Token", userDetails.getUsername());

        // 4. 返回 Token
        return new LoginResponseDto(token);
    }
}
