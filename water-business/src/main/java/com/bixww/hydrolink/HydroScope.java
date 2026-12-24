package com.bixww.hydrolink;

import com.bixww.auth.core.context.DataScopeContext;

import java.util.Collections;
import java.util.Set;

/**
 * ABAC 数据范围辅助。超级管理员不过滤；无权限时由调用方 fail-closed（返回空结果）。
 */
public final class HydroScope {

    private HydroScope() {
    }

    public static boolean isUnrestricted() {
        DataScopeContext.ScopeSnapshot snapshot = DataScopeContext.getSnapshot();
        if (snapshot == null) {
            return false;
        }
        return snapshot.isSuperAdmin() || snapshot.getAllowedStcds() == null;
    }

    public static Set<String> allowedStcds() {
        if (isUnrestricted()) {
            return null;
        }
        Set<String> allowed = DataScopeContext.getAllowedStcds();
        return allowed == null ? Collections.emptySet() : allowed;
    }
}
