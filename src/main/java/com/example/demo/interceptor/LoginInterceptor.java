package com.example.demo.interceptor;

import com.example.demo.common.JwtUtil;
import com.example.demo.common.Result;
import com.example.demo.common.ResultCode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

// 替换为 jakarta.servlet 包
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@Component
public class LoginInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 1. 获取请求头中的 Token
        String token = request.getHeader("Authorization");

        // 2. 没有 Token 或格式错误
        if (token == null || !token.startsWith("Bearer ")) {
            return unauthorized(response);
        }

        // 3. 去掉 "Bearer " 前缀，验证 Token
        try {
            String realToken = token.substring(7);
            jwtUtil.validateTokenAndGetUsername(realToken);
            return true; // 验证通过，放行
        } catch (Exception e) {
            return unauthorized(response);
        }
    }

    // 返回 401 未授权响应
    private boolean unauthorized(HttpServletResponse response) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(401);
        Result<String> result = Result.error(ResultCode.USER_NOT_LOGIN);
        new ObjectMapper().writeValue(response.getWriter(), result);
        return false;
    }
}