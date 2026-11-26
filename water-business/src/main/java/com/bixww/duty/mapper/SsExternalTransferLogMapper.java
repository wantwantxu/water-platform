package com.bixww.duty.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.duty.model.SsExternalTransferLog;
import com.bixww.duty.query.ExternalTransferConfigQuery;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;
import com.bixww.xcommon.vo.IPage;
import com.bixww.xcommon.vo.Page;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Mapper
public interface SsExternalTransferLogMapper extends BaseMapper<SsExternalTransferLog> {

    default IPage<SsExternalTransferLog> list(ExternalTransferConfigQuery query) {
        QueryWrapper<SsExternalTransferLog> queryWrapper = new QueryWrapper<>();

        // 添加查询条件
        if (null != query.getEnable()) {
            queryWrapper.eq("enable", query.getEnable());
        }
        if (null != query.getSendFrequency()) {
            queryWrapper.eq("send_frequency", query.getSendFrequency());
        }
        if (null != query.getStartTime() && null != query.getEndTime()) {
            queryWrapper.between("send_time", query.getStartTime(), query.getEndTime());
        } else {
            if (null != query.getStartTime()) {
                queryWrapper.ge("send_time", query.getStartTime());
            }
            if (null != query.getEndTime()) {
                queryWrapper.le("send_time", query.getEndTime());
            }
        }

        // 排序
        queryWrapper.orderByDesc("send_time");

        // 分页查询
        IPage<SsExternalTransferLog> page = new Page<>(query.getCurrent(), query.getSize());
        return this.selectPage(page, queryWrapper);
    }

    default SsExternalTransferLog getLatestMessage(String stcd, String startTime) {
        QueryWrapperX<SsExternalTransferLog> queryWrapperX = new QueryWrapperX<SsExternalTransferLog>()
                .eqIfPresent("stcd", stcd);

        if (startTime != null) {
            // 使用正确的格式解析
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            LocalDateTime startDateTime = LocalDateTime.parse(startTime, formatter);
            queryWrapperX.ge("send_time", startDateTime);
        }

        queryWrapperX.orderByDesc("send_time")
                .last("LIMIT 1");

        return selectOne(queryWrapperX);
    }

}
