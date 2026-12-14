package com.chefbrain.security.handler;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * 访问拒绝处理器 (AccessDeniedHandler)
 * * 职责：处理已登录用户（Token 有效）访问其 *无权限* 的资源时触发的 403 Forbidden 错误
 * (例如：普通用户访问 /api/v1/admin/** 接口)
 * @author Anyang
 */
@Slf4j
@Component
public class JwtAccessDeniedHandler implements AccessDeniedHandler {

    @Override
    public void handle(HttpServletRequest request,
                       HttpServletResponse response,
                       AccessDeniedException accessDeniedException) throws IOException, ServletException {

        log.warn("权限不足 (403): URI: {}, 错误: {}",
            request.getRequestURI(), accessDeniedException.getMessage());

        // 按照 JSON 格式返回 403
        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(HttpServletResponse.SC_FORBIDDEN); // 403

        String jsonResponse = String.format(
            "{\"code\": %d, \"message\": \"%s\", \"data\": null}",
            HttpServletResponse.SC_FORBIDDEN,
            "权限不足，禁止访问"
        );

        response.getWriter().write(jsonResponse);
    }
}
