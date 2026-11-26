package com.bixww.xcommon.cache;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

@Component
public class GenericRedisCache {

    private static final Logger log = LoggerFactory.getLogger(GenericRedisCache.class);
    private final RedisTemplate<String, Object> redisTemplate;
    private final AtomicBoolean redisAvailable = new AtomicBoolean(true);
    private volatile long degradeCount = 0;
    private static final Object EMPTY = new EmptyMarker();

    public GenericRedisCache(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @FunctionalInterface
    public interface CacheSupplier<T> {
        T get();
    }

    /** 通用获取（推荐） */
    public <T> T get(String key, Class<T> clazz, CacheSupplier<T> supplier, long ttlMinutes) {
        if (!redisAvailable.get()) return supplier.get();

        try {
            Object cacheValue = redisTemplate.opsForValue().get(key);
            if (cacheValue != null) {
                if (cacheValue == EMPTY) return null;
                return clazz.cast(cacheValue);
            }

            T result = supplier.get();
            set(key, result, ttlMinutes);
            return result;

        } catch (Exception e) {
            handleRedisException(e, "get:" + key);
            return supplier.get();
        }
    }

    /** 修复版 getList —— 避免泛型 Lambda 推断问题 */
    public <T> List<T> getList(String key, CacheSupplier<List<T>> supplier, long ttlMinutes) {
        return get(key, List.class, () -> {
            List<T> list = supplier.get();
            return list != null ? list : new ArrayList<T>();
        }, ttlMinutes);
    }

    public void set(String key, Object value, long ttlMinutes) {
        if (!redisAvailable.get()) return;
        try {
            if (value == null) {
                redisTemplate.opsForValue().set(key, EMPTY, Math.max(3, ttlMinutes), TimeUnit.MINUTES);
            } else {
                redisTemplate.opsForValue().set(key, value, ttlMinutes, TimeUnit.MINUTES);
            }
        } catch (Exception e) {
            handleRedisException(e, "set:" + key);
        }
    }

    public void delete(String pattern) {
        if (!redisAvailable.get()) return;
        try {
            Set<String> keys = redisTemplate.keys(pattern);
            if (keys != null && !keys.isEmpty()) redisTemplate.delete(keys);
        } catch (Exception e) {
            handleRedisException(e, "delete:" + pattern);
        }
    }

    public void clearByPrefix(String prefix) {
        delete(prefix + "*");
    }

    private void handleRedisException(Exception e, String op) {
        if (redisAvailable.compareAndSet(true, false)) {
            log.error("Redis异常 → 熔断降级！操作：{}", op, e);
        }
        if (++degradeCount % 50 == 1) {
            log.warn("Redis仍不可用，已降级{}次", degradeCount);
        }
        tryRecover();
    }

    private void tryRecover() {
        new Thread(() -> {
            for (int i = 0; i < 10; i++) {
                try { Thread.sleep(30000); } catch (Exception ignored) {}
                try {
                    redisTemplate.opsForValue().get("___PING___");
                    if (redisAvailable.compareAndSet(false, true)) {
                        log.warn("Redis恢复成功！缓存重新启用");
                        degradeCount = 0;
                    }
                    return;
                } catch (Exception ignored) {}
            }
        }).start();
    }

    private static class EmptyMarker implements java.io.Serializable {
        private EmptyMarker() {}
    }
}