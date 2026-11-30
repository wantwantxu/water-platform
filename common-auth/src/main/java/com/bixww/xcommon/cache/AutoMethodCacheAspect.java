package com.bixww.xcommon.cache;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.expression.Expression;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * 方法被调用时 → 先尝试从 Redis 读缓存
 *              → 命中 → 直接返回
 *              → 未命中 → 执行目标方法 → 结果存入 Redis（带过期时间）→ 返回
 *              → 如果这个方法标注了 clearPrefix=true → 执行完方法后清掉对应 prefix 的所有 key
 */
@Aspect
@Component
public class AutoMethodCacheAspect {
    @Autowired
    private GenericRedisCache cache;

    @Autowired
    private StringRedisTemplate redisTemplate;  // 用于分布式锁

    private final SpelExpressionParser parser = new SpelExpressionParser();

    // 分布式锁相关常量
    private static final String LOCK_PREFIX = "lock:cache:";
    private static final long LOCK_EXPIRE_SECONDS = 15;      // 锁最大持有时间
    private static final long WAIT_RETRY_MS = 150;           // 没抢到锁时的等待时间
    private static final long NULL_VALUE_TTL_SECONDS = 45;   // null值缓存时间（短）

    @Around("@annotation(cached)")
    public Object around(ProceedingJoinPoint pjp, Cached cached) throws Throwable {
        String key = parseKey(cached.key(), pjp);
        long ttlMinutes = cached.expireMinutes();

        // 1. 优先尝试直接读取（GenericRedisCache 内部已处理降级）
        Object cachedValue = cache.get(key, Object.class, () -> null, ttlMinutes);
        if (cachedValue != null) {
            return cachedValue;
        }

        // 2. 缓存 miss，开始防击穿处理
        String lockKey = LOCK_PREFIX + key;

        Boolean acquired = redisTemplate.opsForValue()
                .setIfAbsent(lockKey, Thread.currentThread().getName(), LOCK_EXPIRE_SECONDS, TimeUnit.SECONDS);

        if (Boolean.TRUE.equals(acquired)) {
            try {
                // 双重检查：锁获取后再次读缓存（防止其他线程已完成加载）
                cachedValue = cache.get(key, Object.class, () -> null, ttlMinutes);
                if (cachedValue != null) {
                    return cachedValue;
                }

                // 真正执行业务逻辑
                Object result = pjp.proceed();

                // 缓存结果（null 也缓存，但使用较短 TTL）
                if (result == null) {
                    // 利用 GenericRedisCache 的 null 标记机制，但我们强制短时间
                    cache.set(key, null, Math.min(1, ttlMinutes)); // 至少1分钟，防止太短
                } else {
                    cache.set(key, result, ttlMinutes);
                }

                // 如果配置了 clearPrefix，则执行清除
                if (cached.clearPrefix() && result != null) {
                    cache.clearByPrefix(cached.prefix());
                }

                return result;

            } finally {
                // 释放锁
                redisTemplate.delete(lockKey);
            }
        } else {
            // 没抢到锁：短暂等待后重试读取（大概率别人已加载）
            try {
                Thread.sleep(WAIT_RETRY_MS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

            // 再次尝试读取（这次大概率命中）
            cachedValue = cache.get(key, Object.class, () -> null, ttlMinutes);
            if (cachedValue != null) {
                return cachedValue;
            }

            // 最坏情况：降级直接执行原方法（不回写缓存，避免重复压力）
            // log.warn("缓存击穿降级 - 未抢到锁，直接执行原方法 key={}", key);
            return pjp.proceed();
        }
    }

    private String parseKey(String spel, ProceedingJoinPoint pjp) {
        if (!spel.contains("#") && !spel.contains("'")) {
            return spel; // 普通字符串
        }

        StandardEvaluationContext context = new StandardEvaluationContext();
        String[] paramNames = ((org.aspectj.lang.reflect.MethodSignature) pjp.getSignature()).getParameterNames();
        Object[] args = pjp.getArgs();

        for (int i = 0; i < paramNames.length; i++) {
            context.setVariable(paramNames[i], args[i]);
        }

        Expression exp = parser.parseExpression(spel);
        return exp.getValue(context, String.class);
    }
}