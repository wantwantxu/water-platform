package com.bixww.auth.sys.config;

import org.springframework.stereotype.Component;

/**
 * 原 Swagger2 配置。
 * 移除了 @EnableWebMvc 和 @EnableSwagger2——二者均会引入 WebMvcConfigurationSupport，
 * 在 Spring Boot 中禁用 WebMvcAutoConfiguration（导致 WelcomePageHandlerMapping 等不生效）。
 * Swagger 如需启用，建议用 SpringDoc OpenAPI（原生支持 Spring Boot auto-config）。
 */
@Component
public class SwaggersConfig {
}
