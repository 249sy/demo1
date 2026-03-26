package com.example.demo.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.lang.Nullable;

import java.io.PrintWriter;

public class AuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, @Nullable Object handler) throws Exception {
        // 1. 获取请求方法和URI
        String method = request.getMethod();
        String uri = request.getRequestURI();

        // 2. 细粒度放行规则
        // 规则A：POST /api/users → 允许注册（无需Token）
        boolean isCreateUser = "POST".equalsIgnoreCase(method) && "/api/users".equals(uri);
        // 规则B：GET /api/users/{id} → 允许查询用户信息（无需Token）
        boolean isGetUser = "GET".equalsIgnoreCase(method) && uri.startsWith("/api/users/");

        // 满足公开规则则直接放行
        if (isCreateUser || isGetUser) {
            return true;
        }

        // 3. 敏感操作（DELETE/PUT等）必须校验Token
        String token = request.getHeader("Authorization");
        if (token == null || token.isEmpty()) {
            response.setContentType("application/json;charset=UTF-8");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            String errorJson = "{\"code\":401,\"msg\":\"非法操作：敏感操作 [" + method + "] 需要登录凭证，请重新登录\",\"data\":null}";
            try (PrintWriter writer = response.getWriter()) {
                writer.write(errorJson);
                writer.flush();
            }
            return false;
        }

        // Token存在，放行
        return true;
    }
}