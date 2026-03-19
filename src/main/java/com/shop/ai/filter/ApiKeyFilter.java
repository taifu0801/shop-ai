package com.shop.ai.filter;

import com.shop.ai.dto.Result;
import com.shop.ai.exception.UserNotFoundException;
import com.shop.ai.service.UserService;
import com.shop.ai.utils.JwtUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

/**
 * API密钥过滤器
 *
 * 验证请求中的API密钥，用于API调用的身份验证
 *
 * @author 开发者姓名
 * @version 1.0
 * @since 2024-01-01
 */
@Component
@Slf4j
public class ApiKeyFilter extends OncePerRequestFilter {

    @Value("${app.security.api-key-header}")
    private String apiKeyHeader;

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        // 获取请求路径
        String requestPath = request.getRequestURI();

        // 排除不需要API密钥验证的路径
        if (shouldSkipAuthentication(requestPath)) {
            filterChain.doFilter(request, response);
            return;
        }

        // 先尝试JWT token验证
        String token = extractToken(request);
        if (token != null) {
            try {
                String username = jwtUtils.extractUsername(token);
                if (jwtUtils.validateToken(token, username)) {
                    setAuthentication(username);
                    filterChain.doFilter(request, response);
                    return;
                }
            } catch (Exception e) {
                log.debug("JWT token validation failed: {}", e.getMessage());
            }
        }

        // 然后尝试API密钥验证
        String apiKey = request.getHeader(apiKeyHeader);
        if (apiKey != null) {
            try {
                if (validateApiKey(apiKey)) {
                    filterChain.doFilter(request, response);
                    return;
                }
            } catch (Exception e) {
                log.debug("API key validation failed: {}", e.getMessage());
            }
        }

        // 如果都没有通过验证，返回401错误
        sendUnauthorizedResponse(response, "未提供有效的认证信息");
    }

    /**
     * 判断是否需要跳过认证
     */
    private boolean shouldSkipAuthentication(String requestPath) {
        return requestPath.contains("/swagger-ui") ||
               requestPath.contains("/v3/api-docs") ||
               requestPath.endsWith("/register") ||
               requestPath.endsWith("/login");
    }

    /**
     * 从请求中提取JWT token
     */
    private String extractToken(HttpServletRequest request) {
        String authorization = request.getHeader("Authorization");
        if (authorization != null && authorization.startsWith("Bearer ")) {
            return authorization.substring(7);
        }
        return null;
    }

    /**
     * 验证API密钥
     */
    private boolean validateApiKey(String apiKey) throws Exception {
        try {
            // 从API密钥获取用户信息
            com.shop.ai.dto.UserDTO user = userService.getUserByApiKey(apiKey);
            if (user != null && user.getEnabled()) {
                setAuthentication(user.getUsername());
                return true;
            }
            return false;
        } catch (UserNotFoundException e) {
            return false;
        }
    }

    /**
     * 设置认证信息到SecurityContext
     */
    private void setAuthentication(String username) {
        UserDetails userDetails = new User(username, "", Collections.emptyList());
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                userDetails, null, userDetails.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    /**
     * 发送未授权响应
     */
    private void sendUnauthorizedResponse(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");

        Result<String> result = Result.failure(message, "UNAUTHORIZED");
        response.getWriter().write(objectMapper.writeValueAsString(result));
    }
}