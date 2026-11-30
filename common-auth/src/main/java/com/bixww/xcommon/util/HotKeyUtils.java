package com.bixww.xcommon.util;

import cn.hutool.crypto.digest.DigestUtil;
import com.bixww.auth.core.context.DataScopeContext;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 热点缓存 key 工具类，配合 HotCacheService 使用。
 *
 * 使用示例：
 *   String key = new StringBuilder()
 *       .append("stcd=").append(HotKeyUtils.sortedJoin(param.getStcdList()))
 *       .append("|start=").append(HotKeyUtils.val(param.getStartDate()))
 *       .toString();
 *   // 最终 key 传给 HotCacheService.getOrLoad 的 bizKey
 *   HotKeyUtils.digest(key);
 */
public final class HotKeyUtils {

    private HotKeyUtils() {}

    /**
     * 对原始字符串做 MD5 摘要，用于生成固定长度缓存 key，避免 key 过长。
     */
    public static String digest(String raw) {
        return DigestUtil.md5Hex(raw == null ? "" : raw);
    }

    /**
     * 对集合排序后拼接，保证 [A,B] 和 [B,A] 生成相同 key。
     * 空集合返回 "-"，便于在 key 中占位不遗漏。
     */
    public static String sortedJoin(Collection<String> values) {
        if (values == null || values.isEmpty()) {
            return "-";
        }
        List<String> sorted = new ArrayList<>();
        for (String v : values) {
            if (v != null) sorted.add(v.trim());
        }
        if (sorted.isEmpty()) return "-";
        Collections.sort(sorted);
        return sorted.stream().collect(Collectors.joining(","));
    }

    /**
     * 对任意值安全转字符串，null 转为 "-"，便于 key 拼接时一致。
     */
    public static String val(Object value) {
        return value == null ? "-" : String.valueOf(value);
    }

    public static String dataScope() {
        if (DataScopeContext.isSuperAdmin()) {
            return "ALL";
        }
        Set<String> allowedStcds = DataScopeContext.getAllowedStcds();
        return allowedStcds == null ? "UNSCOPED" : "STCDS:" + sortedJoin(allowedStcds);
    }
}
