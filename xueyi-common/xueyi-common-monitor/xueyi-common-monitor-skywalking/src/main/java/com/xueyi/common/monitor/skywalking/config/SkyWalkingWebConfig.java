package com.xueyi.common.monitor.skywalking.config;

import com.xueyi.common.monitor.skywalking.interceptor.TraceIdInterceptor;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web配置类
 * 用于注册和配置拦截器，实现对HTTP请求的统一处理
 *
 * @author xueyi
 */
@Configuration
public class SkyWalkingWebConfig implements WebMvcConfigurer {

    // 注入TraceId拦截器实例
    @Resource
    private TraceIdInterceptor traceIdInterceptor;

    /**
     * 配置拦截器注册表
     * 1. 添加TraceId拦截器，用于生成和管理请求的traceId
     * 2. 拦截所有路径的请求（/**）
     * 3. 排除特定路径：
     *    - /actuator/**：Spring Boot监控端点
     *    - /swagger-ui/**：Swagger UI页面
     *    - /v3/api-docs/**：OpenAPI文档接口
     *
     * @param registry 拦截器注册表
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(traceIdInterceptor)
                .addPathPatterns("/**")  // 拦截所有请求
                .excludePathPatterns("/actuator/**")  // 排除监控端点
                .excludePathPatterns("/swagger-ui/**")  // 排除Swagger UI
                .excludePathPatterns("/v3/api-docs/**"); // 排除API文档接口
    }
}
