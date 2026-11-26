package com.bixww.auth.basic.annotation;

import com.bixww.auth.basic.config.BasicSecurityAutoConfiguration;
import com.bixww.auth.basic.config.SecurityConfig;
import org.springframework.context.annotation.Import;

import java.lang.annotation.*;

/**
 * Basic 安全模式注解
 *
 * 不再在此处声明 @EnableGlobalMethodSecurity / @EnableWebSecurity，
 * 改由 SecurityConfig 内部声明，避免与 Spring Boot
 * 自动配置重复注册 metaDataSourceAdvisor Bean。
 */
@Documented
@Inherited
@Target({ ElementType.TYPE })
@Retention(RetentionPolicy.RUNTIME)
@Import({ BasicSecurityAutoConfiguration.class, SecurityConfig.class })
public @interface EnableBasicSecurity {

}
