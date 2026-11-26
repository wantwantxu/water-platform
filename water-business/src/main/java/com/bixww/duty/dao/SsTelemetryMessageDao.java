package com.bixww.duty.dao;

import com.baomidou.dynamic.datasource.annotation.DS;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SsTelemetryMessageDao {

    @DS("telemetry")
    public String getLatestMessage(String stcd, String startTime);
}
