package com.bixww.auth.sys.service;

import com.bixww.auth.sys.model.SsSysOperationLog;

public interface SsSysOperationLogService {
    /**
     * 保存登录日志
     */
    int saveLoginLog(SsSysOperationLog ssSysOperationLog);

    /**
     * 统计用户登录失败次数
     *
     * @param username 用户名
     * @return 登录失败次数
     */
    int count(String username, String status);
}
