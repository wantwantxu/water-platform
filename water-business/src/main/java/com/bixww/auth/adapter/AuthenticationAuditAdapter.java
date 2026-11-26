package com.bixww.auth.adapter;

import com.bixww.auth.spi.AuthenticationAuditService;
import com.bixww.auth.spi.LoginAuditRecord;
import com.bixww.sys.model.SsSysOperationLog;
import com.bixww.sys.service.SsSysOperationLogService;
import com.bixww.sys.service.SysUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthenticationAuditAdapter implements AuthenticationAuditService {

    private final SsSysOperationLogService operationLogService;
    private final SysUserService sysUserService;

    @Override
    public void saveLoginLog(LoginAuditRecord record) {
        SsSysOperationLog log = new SsSysOperationLog();
        log.setUserId(record.userId());
        log.setUsername(record.username());
        log.setIpAddress(record.ipAddress());
        log.setUserAgent(record.userAgent());
        log.setModule(record.module());
        log.setOperation(record.operation());
        log.setRequestUri(record.requestUri());
        log.setRequestMethod(record.requestMethod());
        log.setClassMethod(record.classMethod());
        log.setRequestParams(record.requestParams());
        log.setLogType(record.logType());
        log.setStatus(record.status());
        log.setErrorMsg(record.errorMessage());
        log.setCreateTime(record.createTime());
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
