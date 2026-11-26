package com.bixww.auth.spi;

import java.time.LocalDateTime;

public record LoginAuditRecord(
        String userId,
        String username,
        String ipAddress,
        String userAgent,
        String module,
        String operation,
        String requestUri,
        String requestMethod,
        String classMethod,
        String requestParams,
        String logType,
        String status,
        String errorMessage,
        LocalDateTime createTime) {
}
