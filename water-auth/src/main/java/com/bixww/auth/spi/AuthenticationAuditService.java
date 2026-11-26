package com.bixww.auth.spi;

public interface AuthenticationAuditService {

    void saveLoginLog(LoginAuditRecord record);

    int countLoginFailures(String username, String status);

    void lockUser(String username);
}
