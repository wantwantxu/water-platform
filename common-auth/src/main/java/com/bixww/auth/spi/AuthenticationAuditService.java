package com.bixww.auth.spi;

public interface AuthenticationAuditService {

    void saveLoginLog(LoginAuditRecord auditRecord);

    int countLoginFailures(String username, String status);

    void lockUser(String username);
}
