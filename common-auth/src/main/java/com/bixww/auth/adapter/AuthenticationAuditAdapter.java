package com.bixww.auth.adapter;

import com.bixww.auth.spi.AuthenticationAuditService;
import com.bixww.auth.spi.LoginAuditRecord;
import com.bixww.auth.sys.model.SsSysOperationLog;
import com.bixww.auth.sys.service.SsSysOperationLogService;
import com.bixww.auth.sys.service.SysUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthenticationAuditAdapter implements AuthenticationAuditService {

    private final SsSysOperationLogService operationLogService;
    private final SysUserService sysUserService;

    @Override
    public void saveLoginLog(LoginAuditRecord auditRecord) {
        SsSysOperationLog log = new SsSysOperationLog();
        log.setUserId(auditRecord.userId());
        log.setUsername(auditRecord.username());
        log.setIpAddress(auditRecord.ipAddress());
        log.setUserAgent(auditRecord.userAgent());
        log.setModule(auditRecord.module());
        log.setOperation(auditRecord.operation());
        log.setRequestUri(auditRecord.requestUri());
        log.setRequestMethod(auditRecord.requestMethod());
        log.setClassMethod(auditRecord.classMethod());
        log.setRequestParams(auditRecord.requestParams());
        log.setLogType(auditRecord.logType());
        log.setStatus(auditRecord.status());
        log.setErrorMsg(auditRecord.errorMessage());
        log.setCreateTime(auditRecord.createTime());
        operationLogService.saveLoginLog(log);
    }

    @Override
    public int countLoginFailures(String username, String status) {
        return operationLogService.count(username, status);
    }

    @Override
    public void lockUser(String username) {
        sysUserService.updateLockout(username);
    }
}
