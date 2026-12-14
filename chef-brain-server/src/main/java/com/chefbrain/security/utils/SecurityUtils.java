package com.chefbrain.security.utils;

import com.chefbrain.modules.user.entity.User;
import com.chefbrain.modules.user.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

/**
 * Spring Security 安全工具类
 * 职责：从 SecurityContextHolder 中获取当前登录的用户信息
 * @author Anyang
 */
@Slf4j
@Component
public class SecurityUtils {

    private static UserService userService;

    @Autowired
    public void setUserService(UserService userService) {
        SecurityUtils.userService = userService;
    }

    /**
     * 获取当前登录用户的 User 实体
     *
     * @return User 实体
     * @throws RuntimeException 如果用户未登录或在数据库中找不到
     */
    public static User getCurrentUser() {
        UserDetails userDetails = getCurrentUserDetails();
        String username = userDetails.getUsername();

        User user = userService.findByUsername(username);
        if (user == null) {
            log.error("严重安全异常: SecurityContext 中的用户 [{}] 在数据库中不存在!", username);
            throw new RuntimeException("无法获取当前用户信息");
        }
        return user;
    }

    /**
     * 获取当前登录用户的 User ID
     */
    public static Long getCurrentUserId() {
        return getCurrentUser().getUserId();
    }

    /**
     * 从 SecurityContextHolder 获取 UserDetails
     */
    public static UserDetails getCurrentUserDetails() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || !(authentication.getPrincipal() instanceof UserDetails)) {
            log.warn("安全上下文未认证或 Principal 不是 UserDetails");
            // 正常情况下，JwtAuthenticationFilter 和 SecurityConfig 会阻止未认证的访问
            // 但如果发生，这通常是一个 401 错误，由 JwtAuthenticationEntryPoint 处理
            throw new RuntimeException("用户未登录");
        }
        return (UserDetails) authentication.getPrincipal();
    }

    /**
     * 获取当前登录用户的用户名
     */
    public static String getCurrentUsername() {
        return getCurrentUserDetails().getUsername();
    }
}
