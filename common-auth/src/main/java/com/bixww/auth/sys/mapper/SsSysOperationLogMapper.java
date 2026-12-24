package com.bixww.auth.sys.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.auth.sys.model.SsSysOperationLog;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface SsSysOperationLogMapper extends BaseMapper<SsSysOperationLog> {

    default List<SsSysOperationLog> listRecentByModule(String module, int limit) {
        return selectList(new LambdaQueryWrapper<SsSysOperationLog>()
                .select(SsSysOperationLog::getId, SsSysOperationLog::getResponseData, SsSysOperationLog::getCreateTime)
                .eq(SsSysOperationLog::getModule, module)
                .orderByDesc(SsSysOperationLog::getCreateTime)
                .last("LIMIT " + Math.max(1, limit)));
    }
}
