package com.edu.lab.config;

import com.edu.lab.interceptor.AuthInterceptor;
import com.edu.lab.interceptor.LogInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class InterceptorConfig implements WebMvcConfigurer {

    private final LogInterceptor logInterceptor;
    private final AuthInterceptor authInterceptor;

    public InterceptorConfig(LogInterceptor logInterceptor, AuthInterceptor authInterceptor) {
        this.logInterceptor = logInterceptor;
        this.authInterceptor = authInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 1. LogInterceptor chạy trước: ghi log toàn bộ request thuộc /lab8/**
        registry.addInterceptor(logInterceptor)
                .addPathPatterns("/lab8/**");

        // 2. AuthInterceptor chạy sau: bảo vệ trang Admin và Consultant
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/lab8/admin/**", "/lab8/consultant/**")
                .excludePathPatterns("/lab8/auth/**", "/lab8/mail/**");
    }
}
