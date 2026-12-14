package com.chefbrain.security.filter;

import com.chefbrain.security.utils.JwtUtil;
import io.jsonwebtoken.ExpiredJwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * JWT 认证过滤器 (核心)
 * 继承 OncePerRequestFilter 确保每个请求只执行一次
 *
 * (对应 UC-USR-03: 身份认证)
 * @author Anyang
 */
@Slf4j
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserDetailsService userDetailsService;

    private static final String TOKEN_PREFIX = "Bearer ";
    private static final String HEADER_STRING = "Authorization";

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        final String requestURI = request.getRequestURI();

        // 1. 对于登录/注册等白名单路径，直接放行，不进行 Token 校验
        // (注意: 这里的白名单是简化的，最终以 SecurityConfig 中的配置为准)
        if (requestURI.startsWith("/api/v1/auth/")) {
            log.debug("请求 {} 是认证路径，跳过 JWT 过滤器", requestURI);
            filterChain.doFilter(request, response);
            return;
        }

        log.debug("JWT 过滤器开始处理请求: {}", requestURI);

        // 2. 从 Header 获取 Token (Authorization: Bearer ...)
        final String authHeader = request.getHeader(HEADER_STRING);
        String username = null;
        String jwtToken = null;

        if (authHeader != null && authHeader.startsWith(TOKEN_PREFIX)) {
            jwtToken = authHeader.substring(TOKEN_PREFIX.length()).trim();
            try {
                // 3. 使用 JwtUtil 解析用户名
                username = jwtUtil.getUsernameFromToken(jwtToken);
            } catch (IllegalArgumentException e) {
                log.warn("JWT 校验失败: Token 参数非法 (URI: {})", requestURI, e);
            } catch (ExpiredJwtException e) {
                log.warn("JWT 校验失败: Token 已过期 (URI: {})", requestURI, e);
                // (后续可以在这里通过 response 返回 401，但通常由全局异常处理器或 AuthenticationEntryPoint 处理)
            } catch (Exception e) {
                log.warn("JWT 校验失败: Token 解析错误 (URI: {})", requestURI, e);
            }
        } else {
            log.debug("请求 {} 未携带 'Bearer ' Token，跳过认证", requestURI);
        }

        // 4. 核心认证逻辑
        // SecurityContextHolder.getContext().getAuthentication() == null
        // 确保了即使用户携带了 Token，我们也只在 Security 上下文中尚无认证信息时才执行认证
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            log.debug("从 Token 中解析到用户名: {}", username);

            // 5. 使用 UserDetailsServiceImpl 加载用户
            UserDetails userDetails = this.userDetailsService.loadUserByUsername(username);

            // 6. 使用 JwtUtil 校验 Token (用户名匹配且未过期)
            if (jwtUtil.validateToken(jwtToken, userDetails)) {

                // 7. (关键) 创建 AuthenticationToken 并存入 SecurityContext
                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                        userDetails, // principal (当前用户)
                        null,        // credentials (我们使用 JWT，不需要密码)
                        userDetails.getAuthorities() // 权限
                );

                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                // 8. 将认证信息设置到 Spring Security 上下文中
                SecurityContextHolder.getContext().setAuthentication(authentication);
                log.info("用户 [{}] 通过 JWT 认证成功，已设置 SecurityContext (URI: {})", username, requestURI);
            } else {
                log.warn("用户 [{}] 的 JWT 验证失败 (validateToken 返回 false)", username);
            }
        }

        // 9. 无论认证是否成功，都放行请求
        // (如果认证失败，SecurityContext 中没有 Authentication，后续的 Spring Security 授权)
        // (例如 @PreAuthorize) 会自动失败，并由 AccessDeniedHandler 处理)
        filterChain.doFilter(request, response);
    }
}
