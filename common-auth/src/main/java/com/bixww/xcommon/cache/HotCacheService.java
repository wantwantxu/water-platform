package com.bixww.xcommon.cache;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Collection;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;

/**
 * 热点数据缓存服务，内置三类防护：
 *
 * 防击穿：互斥锁（SETNX）+ 双重检查，同一 key 过期时仅一个线程回源重建
 * 防雪崩：TTL 随机抖动（baseTtl + random(jitter)），避免大量 key 同时失效
 * 防穿透：空值也缓存（CacheEnvelope.empty=true），短 TTL，拦截无效查询
 *
 * 命名空间版本号失效（bumpNamespaceVersion）：
 *   写操作后调用此方法，命名空间版本 +1，相关 key 的下一次读请求自动回源重建
 *   旧缓存自然过期，不需要遍历删除
 *
 * 使用示例：
 *   List<MyDto> result = hotCacheService.getOrLoad(
 *       "my_namespace",
 *       HotKeyUtils.digest("stcd=001|start=..."),
 *       new TypeReference&lt;List&lt;MyDto&gt;&gt;() {},
 *       () -> myDao.loadFromDb(param)
 *   );
 *
 *   // 写操作后失效命名空间
 *   hotCacheService.bumpNamespaceVersion("my_namespace");
 */
@Component
public class HotCacheService {

    private static final Logger log = LoggerFactory.getLogger(HotCacheService.class);

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;
    private final HotCacheProperties properties;

    /** 熔断开关：Redis 不可用时置 false，所有操作降级直接回源 */
    private final AtomicBoolean redisAvailable = new AtomicBoolean(true);

    public HotCacheService(StringRedisTemplate redisTemplate,
                           ObjectMapper objectMapper,
                           HotCacheProperties properties) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
        this.properties = properties;
    }

    /**
     * 从缓存读取，未命中时互斥重建。
     *
     * @param namespace     命名空间（如 "river_latest"）
     * @param bizKey        业务 key（建议用 HotKeyUtils.digest 生成摘要）
     * @param typeReference 返回类型描述，支持泛型
     * @param loader        回源函数
     */
    public <T> T getOrLoad(String namespace,
                           String bizKey,
                           TypeReference<T> typeReference,
                           Supplier<T> loader) {
        if (!properties.isEnabled() || !redisAvailable.get()) {
            return loader.get();
        }

        try {
            return doGetOrLoad(namespace, bizKey, typeReference, loader);
        } catch (Exception e) {
            handleRedisFailure(e);
            return loader.get();
        }
    }

    private <T> T doGetOrLoad(String namespace,
                              String bizKey,
                              TypeReference<T> typeReference,
                              Supplier<T> loader) {
        String cacheKey = buildCacheKey(namespace, bizKey);

        // 第一次读
        T cached = tryRead(cacheKey, typeReference);
        if (cached != null || keyExists(cacheKey)) {
            return cached;
        }

        // 拿互斥锁
        String lockKey = cacheKey + ":lock";
        String token = UUID.randomUUID().toString();
        boolean locked = Boolean.TRUE.equals(
                redisTemplate.opsForValue().setIfAbsent(
                        lockKey, token, properties.getLockTtlSeconds(), TimeUnit.SECONDS)
        );

        if (locked) {
            try {
                // 双重检查
                T secondRead = tryRead(cacheKey, typeReference);
                if (secondRead != null || keyExists(cacheKey)) {
                    return secondRead;
                }
                T loaded = loader.get();
                writeCache(cacheKey, loaded);
                return loaded;
            } finally {
                safeUnlock(lockKey, token);
            }
        }

        // 等待其他线程完成重建
        long deadline = System.currentTimeMillis() + properties.getWaitLockMillis();
        while (System.currentTimeMillis() < deadline) {
            sleepQuietly(properties.getRetryIntervalMillis());
            T retry = tryRead(cacheKey, typeReference);
            if (retry != null || keyExists(cacheKey)) {
                return retry;
            }
        }

        // 最坏情况：超时后降级直接回源
        return loader.get();
    }

    /**
     * 命名空间版本 +1，使该命名空间下所有 key 在下一次读时自动回源重建。
     * 建议在写/删除操作后调用。
     */
    public void bumpNamespaceVersion(String namespace) {
        if (!properties.isEnabled() || !redisAvailable.get()) {
            return;
        }
        try {
            redisTemplate.opsForValue().increment(versionKey(namespace));
        } catch (Exception e) {
            handleRedisFailure(e);
        }
    }

    public String getNamespaceVersion(String namespace) {
        if (!properties.isEnabled() || !redisAvailable.get()) {
            return "0";
        }
        try {
            String value = redisTemplate.opsForValue().get(versionKey(namespace));
            return value == null ? "0" : value;
        } catch (Exception e) {
            handleRedisFailure(e);
            return "0";
        }
    }

    // ---- 内部实现 ----

    private void writeCache(String cacheKey, Object value) {
        CacheEnvelope envelope = new CacheEnvelope();
        long ttlSeconds;
        if (isEmptyValue(value)) {
            envelope.setEmpty(true);
            ttlSeconds = withJitter(properties.getNullTtlSeconds());
        } else {
            envelope.setEmpty(false);
            envelope.setData(objectMapper.valueToTree(value));
            ttlSeconds = withJitter(properties.getBaseTtlSeconds());
        }
        try {
            redisTemplate.opsForValue().set(
                    cacheKey,
                    objectMapper.writeValueAsString(envelope),
                    Duration.ofSeconds(ttlSeconds));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Serialize cache envelope failed", e);
        }
    }

    private <T> T tryRead(String cacheKey, TypeReference<T> typeReference) {
        String value = redisTemplate.opsForValue().get(cacheKey);
        if (value == null) {
            return null;
        }
        try {
            CacheEnvelope envelope = objectMapper.readValue(value, CacheEnvelope.class);
            if (Boolean.TRUE.equals(envelope.getEmpty())) {
                return null;
            }
            JsonNode data = envelope.getData();
            if (data == null || data.isNull()) {
                return null;
            }
            return objectMapper.convertValue(data, typeReference);
        } catch (Exception e) {
            log.warn("Failed to deserialize cache key={}, will reload from db", cacheKey, e);
            return null;
        }
    }

    private boolean keyExists(String key) {
        try {
            return Boolean.TRUE.equals(redisTemplate.hasKey(key));
        } catch (DataAccessException ex) {
            return false;
        }
    }

    private void safeUnlock(String lockKey, String token) {
        try {
            String current = redisTemplate.opsForValue().get(lockKey);
            if (Objects.equals(token, current)) {
                redisTemplate.delete(lockKey);
            }
        } catch (Exception ex) {
            log.debug("Unlock ignored for key={}", lockKey, ex);
        }
    }

    private long withJitter(long baseSeconds) {
        long jitter = properties.getTtlJitterSeconds();
        return jitter <= 0 ? baseSeconds
                : baseSeconds + ThreadLocalRandom.current().nextLong(jitter + 1);
    }

    private String buildCacheKey(String namespace, String bizKey) {
        return properties.getKeyPrefix()
                + ":" + namespace
                + ":v" + getNamespaceVersion(namespace)
                + ":" + bizKey;
    }

    private String versionKey(String namespace) {
        return properties.getKeyPrefix() + ":" + namespace + ":version";
    }

    private boolean isEmptyValue(Object value) {
        if (value == null) return true;
        if (value instanceof Collection) return ((Collection<?>) value).isEmpty();
        return false;
    }

    private void sleepQuietly(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void handleRedisFailure(Exception e) {
        if (redisAvailable.compareAndSet(true, false)) {
            log.error("[HotCacheService] Redis 不可用，已熔断降级，所有请求将直接回源", e);
            scheduleRecovery();
        }
    }

    private void scheduleRecovery() {
        Thread t = new Thread(() -> {
            for (int i = 1; i <= 20; i++) {
                sleepQuietly(30_000);
                try {
                    redisTemplate.opsForValue().get("___HOT_CACHE_PING___");
                    if (redisAvailable.compareAndSet(false, true)) {
                        log.warn("[HotCacheService] Redis 恢复，缓存重新启用");
                    }
                    return;
                } catch (Exception ignored) {
                    log.debug("[HotCacheService] Redis 探活第 {} 次仍失败", i);
                }
            }
            log.error("[HotCacheService] Redis 20 次探活均失败，保持熔断状态");
        }, "hot-cache-recovery");
        t.setDaemon(true);
        t.start();
    }

    public static class CacheEnvelope {
        private Boolean empty;
        private JsonNode data;

        public Boolean getEmpty() { return empty; }
        public void setEmpty(Boolean empty) { this.empty = empty; }
        public JsonNode getData() { return data; }
        public void setData(JsonNode data) { this.data = data; }
    }
}
