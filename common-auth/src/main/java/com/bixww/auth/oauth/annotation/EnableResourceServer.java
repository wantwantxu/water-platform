package com.bixww.auth.oauth.annotation;

import com.bixww.auth.oauth.config.ResourceServerAutoConfiguration;
import com.bixww.auth.oauth.config.ResourceServerConfiguration;
import org.springframework.context.annotation.Import;

import java.lang.annotation.*;

/**
 * 资源服务注解（OAuth2 模式）
 *
 * 不再在此处声明 @EnableGlobalMethodSecurity / @EnableWebSecurity，
 * 改由 ResourceServerConfiguration 内部声明，避免与 Spring Boot
 * 自动配置重复注册 metaDataSourceAdvisor Bean。
 */
@Documented
@Inherited
@Target({ ElementType.TYPE })
@Retention(RetentionPolicy.RUNTIME)
@Import({ ResourceServerAutoConfiguration.class, ResourceServerConfiguration.class })
public @interface EnableResourceServer {

}
