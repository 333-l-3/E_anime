package com.example.demo.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class VideoConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        //映射视频目录
        registry.addResourceHandler("/videos/**")
                .addResourceLocations("file:./anime/videos/"); 
        // 封面映射
        registry.addResourceHandler("/covers/**")
                .addResourceLocations("file:./anime/covers/");
    }
}