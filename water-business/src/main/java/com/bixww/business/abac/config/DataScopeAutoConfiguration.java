package com.bixww.business.abac.config;

import com.bixww.auth.abac.cache.PolicyCacheManager;
import com.bixww.business.abac.engine.DefaultPolicyEvaluator;
import com.bixww.auth.abac.engine.PolicyEvaluator;
import com.bixww.auth.abac.engine.PolicyExpressionValidator;
import com.bixww.business.abac.engine.PolicyExpressionParser;
import com.bixww.business.abac.interceptor.DataScopeFilter;
import com.bixww.business.abac.interceptor.DataScopeInterceptor;
import org.apache.ibatis.session.SqlSessionFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.JdbcTemplateAutoConfiguration;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.servlet.Filter;
import java.util.List;

/**
 * ABAC 数据权限自动配置
 *
 * 当项目引入 common-auth 依赖且存在 JdbcTemplate + Redis 时，
 * 自动注册以下组件：
 * <ul>
 *   <li>PolicyEvaluator（策略求值引擎）—— 基于 JdbcTemplate + Redis 缓存</li>
 *   <li>DataScopeInterceptor（MyBatis SQL 注入拦截器）—— 注册为 MyBatis 插件</li>
 *   <li>DataScopeFilter（Servlet 请求过滤器）—— 设置 ThreadLocal 站点集合</li>
 * </ul>
 *
 * 使用方式：业务模块只需引入 common-auth 依赖即可自动生效，
 * 在 Mapper 方法上标注 @DataScope 注解即可启用数据范围过滤。
 */
@Configuration
@ConditionalOnProperty(name = "platform.auth.abac.enabled", havingValue = "true", matchIfMissing = true)
@ConditionalOnClass({JdbcTemplate.class, StringRedisTemplate.class})
@AutoConfigureAfter({JdbcTemplateAutoConfiguration.class, RedisAutoConfiguration.class})
public class DataScopeAutoConfiguration {

    private static final Logger log = LoggerFactory.getLogger(DataScopeAutoConfiguration.class);

    /**
     * 注册策略求值引擎
     * 仅当容器中不存在 PolicyEvaluator 实现时才注册默认实现
     */
    @Bean
    @ConditionalOnBean({JdbcTemplate.class, StringRedisTemplate.class})
    @ConditionalOnMissingBean(PolicyEvaluator.class)
    public PolicyEvaluator policyEvaluator(JdbcTemplate jdbcTemplate, StringRedisTemplate redisTemplate) {
        log.info("ABAC: 注册默认策略求值引擎 DefaultPolicyEvaluator");
        return new DefaultPolicyEvaluator(jdbcTemplate, redisTemplate);
    }

    /**
     * 策略写入校验器：复用运行时解析器，非法表达式在保存阶段即被拒绝。
     */
    @Bean
    @ConditionalOnMissingBean(PolicyExpressionValidator.class)
    public PolicyExpressionValidator policyExpressionValidator() {
        return expression -> PolicyExpressionParser.parse(expression);
    }

    @Bean
    @ConditionalOnBean(RedisConnectionFactory.class)
    @ConditionalOnMissingBean(RedisMessageListenerContainer.class)
    public RedisMessageListenerContainer redisMessageListenerContainer(RedisConnectionFactory connectionFactory) {
        RedisMessageListenerContainer container = new RedisMessageListenerContainer();
        container.setConnectionFactory(connectionFactory);
        return container;
    }

    /**
     * 注册策略缓存管理器
     * 仅当 PolicyEvaluator 存在时才注册，避免在缺少 JdbcTemplate 的环境中启动失败。
     * PolicyCacheManager 监听 Redis Pub/Sub 事件，实现多实例缓存同步。
     */
    @Bean
    @ConditionalOnBean(PolicyEvaluator.class)
    @ConditionalOnMissingBean(PolicyCacheManager.class)
    public PolicyCacheManager policyCacheManager(PolicyEvaluator policyEvaluator, StringRedisTemplate redisTemplate,
                                                 RedisMessageListenerContainer redisMessageListenerContainer) {
        log.info("ABAC: 注册 PolicyCacheManager（策略缓存管理器）");
        PolicyCacheManager manager = new PolicyCacheManager(policyEvaluator, redisTemplate);
        manager.register(redisMessageListenerContainer);
        return manager;
    }

    /**
     * 注册 MyBatis 数据范围拦截器
     * 作为 MyBatis 插件拦截 SELECT 语句，自动追加 stcd IN (...) 条件
     */
    @Bean
    @ConditionalOnMissingBean(DataScopeInterceptor.class)
    public DataScopeInterceptor dataScopeInterceptor() {
        log.info("ABAC: 注册 DataScopeInterceptor（MyBatis 数据范围拦截器）");
        return new DataScopeInterceptor();
    }

    /**
     * 将 DataScopeInterceptor 添加到所有 SqlSessionFactory 的插件链中
     * 支持多数据源场景（多个 SqlSessionFactory）
     */
    @Bean
    public DataScopeInterceptorRegistrar dataScopeInterceptorRegistrar(
            List<SqlSessionFactory> sqlSessionFactoryList,
            DataScopeInterceptor dataScopeInterceptor) {
        log.info("ABAC: 将 DataScopeInterceptor 注册到 {} 个 SqlSessionFactory", sqlSessionFactoryList.size());
        for (SqlSessionFactory sqlSessionFactory : sqlSessionFactoryList) {
            org.apache.ibatis.session.Configuration configuration = sqlSessionFactory.getConfiguration();
            // 避免重复添加
            boolean alreadyAdded = configuration.getInterceptors().stream()
                    .anyMatch(i -> i instanceof DataScopeInterceptor);
            if (!alreadyAdded) {
                configuration.addInterceptor(dataScopeInterceptor);
            }
        }
        return new DataScopeInterceptorRegistrar();
    }

    /**
     * 注册 Servlet 数据范围过滤器
     * 拦截每个请求，根据用户角色求值策略并设置 DataScopeContext
     */
    @Bean
    @ConditionalOnWebApplication
    @ConditionalOnBean(PolicyEvaluator.class)
    public FilterRegistrationBean<DataScopeFilter> dataScopeFilter(PolicyEvaluator policyEvaluator) {
        log.info("ABAC: 注册 DataScopeFilter（Servlet 数据范围过滤器）");
        DataScopeFilter filter = new DataScopeFilter(policyEvaluator);
        FilterRegistrationBean<DataScopeFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(filter);
        registration.addUrlPatterns("/*");
        registration.setOrder(-50);
        registration.setName("dataScopeFilter");
        return registration;
    }

    /**
     * 空的注册器标记类，仅用于提供 Bean 名称
     */
    static class DataScopeInterceptorRegistrar {
    }
}
