package com.chefbrain.security.handler;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * 认证入口点 (AuthenticationEntryPoint)
 * * 职责：处理匿名用户访问受保护资源时触发的 401 Unauthorized 错误
 * (例如：未携带 Token 访问 /api/v1/users/me)
 * @author Anyang
 */
@Slf4j
@Component
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    @Override
    public void commence(HttpServletRequest request,
                         HttpServletResponse response,
                         AuthenticationException authException) throws IOException, ServletException {

        log.warn("认证失败 (401): URI: {}, 错误: {}",
            request.getRequestURI(), authException.getMessage());

        // 严格按照《接口文档》 规定的 401 错误格式返回 JSON
        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED); // 401

        String jsonResponse = String.format(
            "{\"code\": %d, \"message\": \"%s\", \"data\": null}",
            HttpServletResponse.SC_UNAUTHORIZED,
            "未经授权，请先登录" //
        );

        response.getWriter().write(jsonResponse);
    }
}
