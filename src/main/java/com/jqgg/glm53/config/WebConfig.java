package com.jqgg.glm53.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.http.CacheControl;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.List;

/**
 * Web MVC 配置：
 *   1. 注册后台鉴权拦截器（/api/admin/**，排除登录接口）
 *   2. 把上传目录映射为 /uploads/** 静态资源，供前端直接访问图片
 *   3. 前端 history 路由的入口转发（/admin → index.html，由 Vue Router 接管）
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final AdminAuthInterceptor adminAuthInterceptor;
    private final AppProperties appProperties;

    public WebConfig(AdminAuthInterceptor adminAuthInterceptor, AppProperties appProperties) {
        this.adminAuthInterceptor = adminAuthInterceptor;
        this.appProperties = appProperties;
    }

    @Override
    public void extendMessageConverters(List<HttpMessageConverter<?>> converters) {
        // 明确声明 JSON 响应使用 UTF-8，避免部分客户端按本地编码解析中文。
        converters.stream()
                .filter(JacksonJsonHttpMessageConverter.class::isInstance)
                .map(JacksonJsonHttpMessageConverter.class::cast)
                .forEach(c -> c.setDefaultCharset(StandardCharsets.UTF_8));
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(adminAuthInterceptor)
                .addPathPatterns("/api/admin/**")
                .excludePathPatterns("/api/admin/login");
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 前端构建产物文件名带内容哈希，内容变化即换名，可安全长期强缓存
        registry.addResourceHandler("/assets/**")
                .addResourceLocations("classpath:/static/assets/")
                .setCacheControl(CacheControl.maxAge(Duration.ofDays(365)).cachePublic().immutable());

        // 手机端独立前端：静态资源位于 classpath:/static/m/
        registry.addResourceHandler("/m/assets/**")
                .addResourceLocations("classpath:/static/m/assets/")
                .setCacheControl(CacheControl.maxAge(Duration.ofDays(365)).cachePublic().immutable());

        // 上传目录（相对应用工作目录）→ /uploads/**；目录不存在时也注册，首次上传会自动创建
        Path uploadPath = Paths.get(appProperties.getUploadDir()).toAbsolutePath().normalize();
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(uploadPath.toUri().toString());
    }

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        // 电脑端单页应用（history 路由）：直接访问 /admin、/verify/** 或刷新时转发到 index.html
        registry.addViewController("/admin").setViewName("forward:/index.html");
        registry.addViewController("/verify/**").setViewName("forward:/index.html");

        // 手机端单页应用：/m/ 与 /m/admin 都转发到手机端 index.html
        registry.addViewController("/m").setViewName("forward:/m/index.html");
        registry.addViewController("/m/").setViewName("forward:/m/index.html");
        registry.addViewController("/m/admin").setViewName("forward:/m/index.html");
    }
}
