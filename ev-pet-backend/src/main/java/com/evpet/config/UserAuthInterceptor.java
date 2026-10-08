package com.evpet.config;

import com.evpet.utils.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * 用户端全局鉴权拦截器：原先 /api/**（除 /api/admin/**）完全无鉴权，
 * 任何人可操作任意用户数据。现统一要求携带有效 Bearer token，
 * 并将 userId 放入 request attribute 供控制器复用。
 */
@Component
public class UserAuthInterceptor implements HandlerInterceptor {

    public static final String ATTR_USER_ID = "userId";

    private final JwtUtil jwtUtil;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public UserAuthInterceptor(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (HttpMethod.OPTIONS.matches(request.getMethod())) {
            return true;
        }
        String token = request.getHeader("Authorization");
        if (token == null || token.isBlank()) {
            return reject(response, "未登录");
        }
        String actualToken = token.trim();
        if (actualToken.toLowerCase().startsWith("bearer ")) {
            actualToken = actualToken.substring(7);
        }
        Long userId;
        try {
            if (!jwtUtil.validateToken(actualToken)) {
                return reject(response, "Token无效或已过期");
            }
            userId = jwtUtil.getUserIdFromToken(actualToken);
        } catch (Exception e) {
            return reject(response, "Token无效或已过期");
        }
        if (userId == null || userId <= 0) {
            return reject(response, "Token无效");
        }
        request.setAttribute(ATTR_USER_ID, userId);
        return true;
    }

    private boolean reject(HttpServletResponse response, String message) throws Exception {
        response.setStatus(401);
        response.setContentType("application/json;charset=UTF-8");
        Map<String, Object> body = new HashMap<>();
        body.put("code", 401);
        body.put("message", message);
        body.put("data", null);
        response.getOutputStream().write(objectMapper.writeValueAsString(body).getBytes(StandardCharsets.UTF_8));
        return false;
    }
}
