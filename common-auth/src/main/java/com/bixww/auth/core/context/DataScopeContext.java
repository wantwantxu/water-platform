package com.bixww.auth.core.context;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.function.Supplier;

/**
 * 数据范围上下文（ThreadLocal）
 *
 * 存储当前用户允许访问的站点编码集合。
 * 由 DataScopeFilter 设置懒加载解析器，MyBatis 拦截器首次遇到 @DataScope 查询时才真正求值，
 * 同一请求内复用结果；后台任务必须显式通过 {@link #runWithSystemScope(Set, Runnable)}
 * 或 {@link #callWithSystemScope(Set, Callable)} 声明作用域，避免无上下文时意外放行。
 */
public final class DataScopeContext {

    private static final Logger log = LoggerFactory.getLogger(DataScopeContext.class);

    private static final ThreadLocal<ScopeSnapshot> SNAPSHOT = new ThreadLocal<>();
    private static final ThreadLocal<Supplier<ScopeSnapshot>> RESOLVER = new ThreadLocal<>();

    private DataScopeContext() {
    }

    /**
     * 一次请求的最终数据范围快照。
     */
    public static final class ScopeSnapshot {
        private final Set<String> allowedStcds;
        private final boolean superAdmin;
        private final String version;
        private final boolean system;

        public ScopeSnapshot(Set<String> allowedStcds, boolean superAdmin, String version, boolean system) {
            this.allowedStcds = superAdmin || allowedStcds == null
                    ? null
                    : Collections.unmodifiableSet(new LinkedHashSet<>(allowedStcds));
            this.superAdmin = superAdmin;
            this.version = version;
            this.system = system;
        }

        /** 允许访问的站点；null 表示不过滤（超级管理员）。 */
        public Set<String> getAllowedStcds() {
            return allowedStcds;
        }

        public boolean isSuperAdmin() {
            return superAdmin;
        }

        /** 用于缓存的授权版本。角色/策略/站点属性变化时必须变化。 */
        public String getVersion() {
            return version;
        }

        /** 是否后台任务显式声明的系统作用域。 */
        public boolean isSystem() {
            return system;
        }

        public static ScopeSnapshot empty() {
            return new ScopeSnapshot(Collections.emptySet(), false, "empty", false);
        }

        public static ScopeSnapshot all(String version) {
            return new ScopeSnapshot(null, true, version == null ? "superadmin" : version, false);
        }

        public static ScopeSnapshot of(Set<String> stcds, String version) {
            Set<String> safe = stcds == null ? Collections.emptySet() : stcds;
            String v = version == null ? versionOf(safe) : version;
            return new ScopeSnapshot(safe, false, v, false);
        }

        public static ScopeSnapshot system(Set<String> stcds, String version) {
            String v = version == null ? "system:" + versionOf(stcds == null ? Collections.emptySet() : stcds) : version;
            return new ScopeSnapshot(stcds, false, v, true);
        }
    }

    /**
     * 设置当前请求的懒加载解析器。首次调用 getSnapshot() 时求值一次并缓存。
     */
    public static void setResolver(Supplier<ScopeSnapshot> resolver) {
        RESOLVER.set(resolver);
        SNAPSHOT.remove();
    }

    /**
     * 设置已求值的快照（过滤器/WebSocket/后台任务使用）。
     */
    public static void setSnapshot(ScopeSnapshot snapshot) {
        RESOLVER.remove();
        SNAPSHOT.set(snapshot == null ? ScopeSnapshot.empty() : snapshot);
    }

    /**
     * 获取当前快照；未设置上下文时返回 null。
     */
    public static ScopeSnapshot getSnapshot() {
        ScopeSnapshot snapshot = SNAPSHOT.get();
        if (snapshot != null) {
            return snapshot;
        }
        Supplier<ScopeSnapshot> resolver = RESOLVER.get();
        if (resolver == null) {
            return null;
        }
        try {
            snapshot = resolver.get();
        } catch (RuntimeException e) {
            log.error("数据范围求值失败，按无权限处理", e);
            snapshot = ScopeSnapshot.empty();
        }
        if (snapshot == null) {
            snapshot = ScopeSnapshot.empty();
        }
        SNAPSHOT.set(snapshot);
        RESOLVER.remove();
        return snapshot;
    }

    /**
     * 设置允许访问的站点编码集合（兼容原有调用方式）。
     */
    public static void setAllowedStcds(Set<String> stcds) {
        setSnapshot(ScopeSnapshot.of(stcds, null));
    }

    /**
     * 获取允许访问的站点编码集合；未设置上下文时返回 null。
     */
    public static Set<String> getAllowedStcds() {
        ScopeSnapshot snapshot = getSnapshot();
        return snapshot == null ? null : snapshot.getAllowedStcds();
    }

    /**
     * 设置超级管理员标记（兼容原有调用方式）。
     */
    public static void setSuperAdmin(boolean isSuperAdmin) {
        ScopeSnapshot current = SNAPSHOT.get();
        if (isSuperAdmin) {
            setSnapshot(ScopeSnapshot.all(current == null ? null : current.getVersion()));
            return;
        }
        Set<String> allowed = current == null || current.getAllowedStcds() == null
                ? Collections.emptySet() : current.getAllowedStcds();
        setSnapshot(new ScopeSnapshot(allowed, false, current == null ? null : current.getVersion(),
                current != null && current.isSystem()));
    }

    /**
     * 是否超级管理员（跳过数据过滤）。
     */
    public static boolean isSuperAdmin() {
        ScopeSnapshot snapshot = getSnapshot();
        return snapshot != null && snapshot.isSuperAdmin();
    }

    /**
     * 当前授权版本，用于 MappedStatement / 作用域快照缓存。
     */
    public static String getScopeVersion() {
        ScopeSnapshot snapshot = getSnapshot();
        return snapshot == null ? null : snapshot.getVersion();
    }

    /**
     * 后台任务显式声明系统作用域：在 scope 内正常执行数据过滤，scope 为 null 表示全部站点。
     */
    public static void runWithSystemScope(Set<String> stcds, Runnable task) {
        ScopeSnapshot previous = SNAPSHOT.get();
        Supplier<ScopeSnapshot> previousResolver = RESOLVER.get();
        try {
            setSnapshot(ScopeSnapshot.system(stcds, null));
            task.run();
        } finally {
            restore(previous, previousResolver);
        }
    }

    /**
     * 后台任务显式声明系统作用域，支持返回值。
     */
    public static <T> T callWithSystemScope(Set<String> stcds, Callable<T> task) throws Exception {
        ScopeSnapshot previous = SNAPSHOT.get();
        Supplier<ScopeSnapshot> previousResolver = RESOLVER.get();
        try {
            setSnapshot(ScopeSnapshot.system(stcds, null));
            return task.call();
        } finally {
            restore(previous, previousResolver);
        }
    }

    private static void restore(ScopeSnapshot previous, Supplier<ScopeSnapshot> previousResolver) {
        SNAPSHOT.remove();
        RESOLVER.remove();
        if (previousResolver != null) {
            RESOLVER.set(previousResolver);
        }
        if (previous != null) {
            SNAPSHOT.set(previous);
        }
    }

    /**
     * 兼容没有显式版本的调用方：用集合内容生成稳定的作用域版本。
     */
    public static String versionOf(Set<String> stcds) {
        if (stcds == null || stcds.isEmpty()) {
            return "empty";
        }
        return "set:" + stcds.hashCode() + ":" + stcds.size();
    }

    /**
     * 清除上下文（请求/任务结束时调用）。
     */
    public static void clear() {
        SNAPSHOT.remove();
        RESOLVER.remove();
    }
}
