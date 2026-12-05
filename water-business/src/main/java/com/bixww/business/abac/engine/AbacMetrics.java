package com.bixww.business.abac.engine;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.atomic.LongAdder;

/**
 * ABAC 轻量可观测性。
 *
 * 不依赖 Actuator，避免为了几个指标引入额外 starter；每 200 次求值输出一次摘要日志，
 * 可直接接入现有日志采集/告警链路。接入 Micrometer 时只需把这里的方法改为打点即可。
 */
public final class AbacMetrics {

    private static final Logger log = LoggerFactory.getLogger(AbacMetrics.class);
    private static final LongAdder EVALUATIONS = new LongAdder();
    private static final LongAdder SCOPE_HITS = new LongAdder();
    private static final LongAdder SCOPE_MISSES = new LongAdder();
    private static final LongAdder SQL_INJECTIONS = new LongAdder();
    private static final LongAdder EMPTY_SCOPES = new LongAdder();

    private AbacMetrics() {
    }

    public static void recordEvaluation() {
        EVALUATIONS.increment();
        reportIfNeeded();
    }

    public static void recordScopeCacheHit() {
        SCOPE_HITS.increment();
    }

    public static void recordScopeCacheMiss() {
        SCOPE_MISSES.increment();
    }

    public static void recordSqlInjection(int stationCount) {
        SQL_INJECTIONS.increment();
        if (stationCount == 0) {
            EMPTY_SCOPES.increment();
        }
    }

    private static void reportIfNeeded() {
        long count = EVALUATIONS.sum();
        if (count == 0 || count % 200 != 0) {
            return;
        }
        long hits = SCOPE_HITS.sum();
        long misses = SCOPE_MISSES.sum();
        double hitRate = hits + misses == 0 ? 0 : (double) hits * 100 / (hits + misses);
        log.info("ABAC指标: evaluations={}, scopeCacheHitRate={}%, sqlInjections={}, emptyScopes={}",
                count, String.format("%.1f", hitRate), SQL_INJECTIONS.sum(), EMPTY_SCOPES.sum());
    }
}
