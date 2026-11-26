package com.bixww.secure.abac.context;

import java.util.Set;

/**
 * 数据范围上下文（ThreadLocal）
 *
 * 存储当前用户允许访问的站点编码集合。
 * 由 DataScopeInterceptor 在请求进入时设置，业务代码可通过此上下文获取数据范围。
 */
public class DataScopeContext {

    private static final ThreadLocal<Set<String>> ALLOWED_STCDS = new ThreadLocal<>();

    /** 标记当前用户是否为超级管理员（跳过数据过滤） */
    private static final ThreadLocal<Boolean> SUPER_ADMIN = new ThreadLocal<>();

    /**
     * 设置允许访问的站点编码集合
     */
    public static void setAllowedStcds(Set<String> stcds) {
        ALLOWED_STCDS.set(stcds);
    }

    /**
     * 获取允许访问的站点编码集合
     */
    public static Set<String> getAllowedStcds() {
        return ALLOWED_STCDS.get();
    }

    /**
     * 设置超级管理员标记
     */
    public static void setSuperAdmin(boolean isSuperAdmin) {
        SUPER_ADMIN.set(isSuperAdmin);
    }

    /**
     * 是否超级管理员（跳过数据过滤）
     */
    public static boolean isSuperAdmin() {
        Boolean flag = SUPER_ADMIN.get();
        return flag != null && flag;
    }

    /**
     * 清除上下文（请求结束时调用）
     */
    public static void clear() {
        ALLOWED_STCDS.remove();
        SUPER_ADMIN.remove();
    }
}
