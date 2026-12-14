package com.chefbrain.config;

import com.chefbrain.security.filter.JwtAuthenticationFilter;
import com.chefbrain.security.handler.JwtAccessDeniedHandler;
import com.chefbrain.security.handler.JwtAuthenticationEntryPoint;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Spring Security 核心配置
 * 整合 JWT、MyBatis-Plus 和 BCrypt
 * @author Anyang
 */
@Slf4j
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Autowired
    private JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

    @Autowired
    private JwtAccessDeniedHandler jwtAccessDeniedHandler;

    /**
     * (NFR-02) 密码编码器：BCrypt
     * 声明 PasswordEncoder Bean，Spring Security 会自动使用它来比对密码
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        log.info("加载 PasswordEncoder (BCrypt)...");
        return new BCryptPasswordEncoder();
    }

    /**
     * 认证管理器 (AuthenticationManager)
     * 在 UC-USR-02 (登录) 接口中需要手动调用此 Bean 来执行认证
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        log.info("加载 AuthenticationManager...");
        return authenticationConfiguration.getAuthenticationManager();
    }

    /**
     * Security 过滤器链
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        log.info("配置 SecurityFilterChain...");

        http
                // 1. (CSRF) 禁用 CSRF，因为我们使用 JWT
                .csrf(AbstractHttpConfigurer::disable)

                // 2. (Session) 设置会话管理为 STATELESS (无状态)
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                // 3. (Authorization) 配置 HTTP 请求授权
                .authorizeHttpRequests(authz -> authz
                        // 3.1 (白名单) 允许《接口文档》 中所有 "是否鉴权: 否" 的 API
                        .requestMatchers(
                                "/api/v1/auth/register",        // 2.1 用户注册
                                "/api/v1/auth/login",           // 2.2 用户登录
                                "/api/v1/recipes/search",       // 5.2 关键词搜索
                                "/api/v1/recipes/{recipeId}",   // 5.3 获取详情
                                "/api/v1/recommend/similar/**"  // 5.4 获取相似菜谱

                        ).permitAll()

                        // 3.2 (后台管理) 仅限特定权限 (我们将在 Controller 中使用 @PreAuthorize)
                        // .requestMatchers("/api/v1/admin/**").hasRole("ADMIN")

                        // 3.3 (其他) 除白名单外，所有其他请求都需要认证
                        .anyRequest().authenticated()
                )

                // 4. (Filter) 将我们的 JWT 过滤器添加到 Spring Security 链中
                // 必须在 UsernamePasswordAuthenticationFilter 之前
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)

                // 5. (Exception Handling) 配置自定义的 401 和 403 处理器
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint(jwtAuthenticationEntryPoint) // 处理 401
                        .accessDeniedHandler(jwtAccessDeniedHandler)          // 处理 403
                );

        return http.build();
    }
}
