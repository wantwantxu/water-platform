package com.bixww.xcommon.cache;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 热点缓存参数配置
 * 防击穿：互斥锁重建；防雪崩：TTL随机抖动；防穿透：空值短TTL缓存
 *
 * 配置前缀：platform.hot-cache
 *
 * 示例 application.yml：
 *   platform:
 *     hot-cache:
 *       enabled: true
 *       base-ttl-seconds: 180
 *       null-ttl-seconds: 45
 *       ttl-jitter-seconds: 90
 *       lock-ttl-seconds: 8
 *       wait-lock-millis: 240
 *       retry-interval-millis: 40
 */
@Component
@ConfigurationProperties(prefix = "platform.hot-cache")
public class HotCacheProperties {

    private boolean enabled = true;
    private String keyPrefix = "hot";
    private long baseTtlSeconds = 180;
    private long nullTtlSeconds = 45;
    private long ttlJitterSeconds = 90;
    private long lockTtlSeconds = 8;
    private long waitLockMillis = 240;
    private long retryIntervalMillis = 40;

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }

    public String getKeyPrefix() { return keyPrefix; }
    public void setKeyPrefix(String keyPrefix) { this.keyPrefix = keyPrefix; }

    public long getBaseTtlSeconds() { return baseTtlSeconds; }
    public void setBaseTtlSeconds(long baseTtlSeconds) { this.baseTtlSeconds = baseTtlSeconds; }

    public long getNullTtlSeconds() { return nullTtlSeconds; }
    public void setNullTtlSeconds(long nullTtlSeconds) { this.nullTtlSeconds = nullTtlSeconds; }

    public long getTtlJitterSeconds() { return ttlJitterSeconds; }
    public void setTtlJitterSeconds(long ttlJitterSeconds) { this.ttlJitterSeconds = ttlJitterSeconds; }

    public long getLockTtlSeconds() { return lockTtlSeconds; }
    public void setLockTtlSeconds(long lockTtlSeconds) { this.lockTtlSeconds = lockTtlSeconds; }

    public long getWaitLockMillis() { return waitLockMillis; }
    public void setWaitLockMillis(long waitLockMillis) { this.waitLockMillis = waitLockMillis; }

    public long getRetryIntervalMillis() { return retryIntervalMillis; }
    public void setRetryIntervalMillis(long retryIntervalMillis) { this.retryIntervalMillis = retryIntervalMillis; }
}
