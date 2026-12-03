package com.jqgg.glm53.config;

import com.jqgg.glm53.service.AdminTokenService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.nio.charset.StandardCharsets;

/**
 * 后台管理接口鉴权拦截器。
 * 拦截 /api/admin/** 下除登录外的全部请求，校验请求头 X-Admin-Token；
 * 校验失败返回 401，由前端引导重新输入密码。
 */
@Component
public class AdminAuthInterceptor implements HandlerInterceptor {

    /** 前端携带令牌的请求头名称 */
    public static final String TOKEN_HEADER = "X-Admin-Token";

    private final AdminTokenService adminTokenService;

    public AdminAuthInterceptor(AdminTokenService adminTokenService) {
        this.adminTokenService = adminTokenService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        String token = request.getHeader(TOKEN_HEADER);
        if (token != null && !token.isBlank() && adminTokenService.isValid(token)) {
            return true;
        }
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write("{\"success\":false,\"message\":\"未登录或登录已过期，请重新验证管理密码\",\"data\":null}");
        return false;
    }
}
