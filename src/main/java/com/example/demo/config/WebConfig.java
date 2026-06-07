package com.example.demo.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private LoginInterceptor loginInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(loginInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/login",
                        "/register",
                        "/logout",
                        "/api/auth/status",
                        "/api/anime/list",
                        "/api/episode/list",
                        "/api/history/progress",  // 明确放行
                        "/api/history/recent",    // 明确放行
                        "/api/history/report",    // 明确放行
                        "/videos/**",
                        "/covers/**",
                        "/**/*.html",
                        "/**/*.css",
                        "/**/*.js"
                );
    }
}