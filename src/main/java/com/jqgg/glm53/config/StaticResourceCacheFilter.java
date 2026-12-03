package com.jqgg.glm53.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * 静态资源缓存策略：
 *   - /assets/** 是带内容哈希的构建产物，文件名随内容变化，可长期强缓存；
 *   - 首页、index.html 与 /admin 入口禁止缓存，避免前端重新构建后
 *     浏览器仍使用旧 HTML 去请求已被删除的旧哈希资源（表现为页面无样式）；
 *   - 上传图片与示例图片按天缓存。
 */
@Component
public class StaticResourceCacheFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String path = request.getRequestURI();
        if (path != null) {
            if (path.startsWith("/assets/") || path.startsWith("/m/assets/")) {
                response.setHeader(HttpHeaders.CACHE_CONTROL, "public, max-age=31536000, immutable");
            } else if (path.startsWith("/uploads/") || path.startsWith("/img/")
                    || "/favicon.svg".equals(path) || "/m/favicon.svg".equals(path)) {
                response.setHeader(HttpHeaders.CACHE_CONTROL, "public, max-age=86400");
            } else if ("/".equals(path) || "/index.html".equals(path) || "/admin".equals(path)
                    || "/m/".equals(path) || "/m/index.html".equals(path) || "/m/admin".equals(path)) {
                response.setHeader(HttpHeaders.CACHE_CONTROL, "no-cache, must-revalidate");
            }
        }
        filterChain.doFilter(request, response);
    }
}
