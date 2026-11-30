package com.bixww.sl.util;

import com.bixww.auth.core.context.DataScopeContext;
import org.springframework.security.access.AccessDeniedException;

import java.util.Collection;
import java.util.Set;

public final class StationAccessGuard {

    private StationAccessGuard() {
    }

    public static void checkStations(Collection<String> stcds) {
        if (DataScopeContext.isSuperAdmin()) {
            return;
        }
        Set<String> allowed = DataScopeContext.getAllowedStcds();
        if (allowed == null || stcds == null || stcds.isEmpty()) {
            throw new AccessDeniedException("没有该站点的数据权限");
        }
        for (String stcd : stcds) {
            if (stcd == null || !allowed.contains(stcd)) {
                throw new AccessDeniedException("没有该站点的数据权限");
            }
        }
    }
}
