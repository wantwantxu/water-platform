package com.bixww.auth.sys.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.bixww.auth.sys.mapper.SsSysOperationLogMapper;
import com.bixww.auth.sys.model.SsSysOperationLog;
import com.bixww.auth.sys.service.SsSysOperationLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class SsSysOperationLogServiceImpl implements SsSysOperationLogService {
    @Autowired
    private SsSysOperationLogMapper mapper;

    @Override
    public int saveLoginLog(SsSysOperationLog ssSysOperationLog) {
        return mapper.insert(ssSysOperationLog);
    }

    @Override
    public int count(String username, String status) {
        // 查询当天或最近一段时间该用户登录失败次数
        LambdaQueryWrapper<SsSysOperationLog> query = new LambdaQueryWrapper<>();
        query.eq(SsSysOperationLog::getUsername, username)
                .eq(SsSysOperationLog::getStatus, status)
                .ge(SsSysOperationLog::getCreateTime, LocalDateTime.now().withHour(0).withMinute(0).withSecond(0).withNano(0));
        return Math.toIntExact(mapper.selectCount(query)); // count 返回 long，转 int
    }

}
