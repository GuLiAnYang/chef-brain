package com.chefbrain.security.service;

import com.chefbrain.modules.user.entity.User;
import com.chefbrain.modules.user.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * @author Anyang
 * @version 1.0.0
 * @date 2025/11/09 08:11:57
 * @description
 */
@Slf4j
@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    private UserService userService;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.info("Spring Security 正在尝试加载用户: {}", username);

        // 1. 查找用户
        User user = userService.findByUsername(username);

        // 2. 检查用户是否存在
        if (user == null) {
            log.warn("认证失败: 未找到用户 {}", username);
            throw new UsernameNotFoundException("用户名或密码错误");
        }

        // ( 3. 检查用户状态 )
        if (user.getStatus() != null && user.getStatus() == 1) {
            log.warn("认证失败: 用户 {} 已被禁用 (Status=1)", username);
            // Spring Security 会捕获此异常并返回 401
            throw new DisabledException("该账户已被禁用，请联系管理员");
        }

        // 4. (核心修改) 加载角色
        Collection<GrantedAuthority> authorities = new ArrayList<>();
        if (user.getRole() != null && !user.getRole().isEmpty()) {
            authorities.add(new SimpleGrantedAuthority(user.getRole()));
            log.info("已加载用户 {}, 角色: {}, 状态: {}", username, user.getRole(), user.getStatus());
        } else {
            log.warn("用户 {} 没有定义角色", username);
        }

        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                authorities // 传入权限列表
        );
    }
}
