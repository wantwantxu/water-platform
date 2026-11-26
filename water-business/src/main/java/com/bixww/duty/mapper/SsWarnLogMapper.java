package com.bixww.duty.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.duty.model.SsWarnLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface SsWarnLogMapper extends BaseMapper<SsWarnLog> {

    /**
     * 插入告警记录，若 stcd + warn_type + tm 已存在则跳过（ON CONFLICT DO NOTHING）
     * 需要数据库存在唯一约束：uk_warn_log_stcd_type_tm (stcd, warn_type, tm)
     *
     * @param warnLog 告警记录
     * @return 影响行数，0 表示重复跳过，1 表示插入成功
     */
    int insertIgnore(@Param("warnLog") SsWarnLog warnLog);
}
