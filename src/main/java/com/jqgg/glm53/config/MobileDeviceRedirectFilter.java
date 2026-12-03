package com.jqgg.glm53.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Locale;

/**
 * 按设备类型选择前端：
 *   - 手机/平板访问 / 或 /admin 时重定向到 /m/ 与 /m/admin（手机端独立前端）；
 *   - 电脑端继续使用根路径下的电脑端前端。
 *
 * <p>同时兼容 User-Agent 与 Chromium 的 Sec-CH-UA-Mobile 客户端提示。
 * 手机端和电脑端共用同一套 /api 后端与数据库。</p>
 */
@Component
public class MobileDeviceRedirectFilter extends OncePerRequestFilter {

    private static final String VARY = "User-Agent, Sec-CH-UA-Mobile";

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String path = request.getRequestURI();
        String contextPath = request.getContextPath();
        if (!contextPath.isEmpty() && path.startsWith(contextPath)) {
            path = path.substring(contextPath.length());
        }

        // /m 统一补斜杠，保证 Vite base=/m/ 下的路由和资源路径一致
        if ("/m".equals(path)) {
            response.setHeader("Vary", VARY);
            response.sendRedirect(contextPath + "/m/");
            return;
        }

        if ("/".equals(path) || "/admin".equals(path)) {
            response.setHeader("Vary", VARY);
            if (isMobile(request)) {
                String target = "/admin".equals(path) ? "/m/admin" : "/m/";
                String query = request.getQueryString();
                if (query != null && !query.isBlank()) {
                    target += "?" + query;
                }
                response.sendRedirect(contextPath + target);
                return;
            }
        }

        filterChain.doFilter(request, response);
    }

    private boolean isMobile(HttpServletRequest request) {
        String clientHint = request.getHeader("Sec-CH-UA-Mobile");
        if (clientHint != null && !clientHint.isBlank()) {
            return "?1".equals(clientHint.trim()) || "true".equalsIgnoreCase(clientHint.trim());
        }
        String ua = request.getHeader("User-Agent");
        if (ua == null) {
            return false;
        }
        String lower = ua.toLowerCase(Locale.ROOT);
        return lower.contains("mobile")
                || lower.contains("android")
                || lower.contains("iphone")
                || lower.contains("ipad")
                || lower.contains("ipod")
                || lower.contains("harmonyos")
                || lower.contains("windows phone");
    }
}
