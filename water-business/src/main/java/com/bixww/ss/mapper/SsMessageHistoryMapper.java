package com.bixww.ss.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.ss.model.SsMessageHistory;
import com.bixww.ss.query.SsMessageQuery;
import com.bixww.ss.query.SsQuery;
import com.bixww.xcommon.util.StringUtils;

import java.util.List;

public interface SsMessageHistoryMapper extends BaseMapper<SsMessageHistory> {

    default List<SsMessageHistory> list(SsMessageQuery query) {
        String name = query.getName();
        String startDate = query.getStartDate();
        String endDate = query.getEndDate();
        String sendStatus = query.getSendStatus();
        String msgType = query.getMsgType();
        return selectList(new QueryWrapper<SsMessageHistory>().like(StringUtils.isNotBlank(name),"name",name).eq(StringUtils.isNotBlank(msgType),"msg_type",msgType).eq(StringUtils.isNotBlank(sendStatus),"send_status",sendStatus).between("tm",startDate,endDate).orderByDesc("tm"));
    }
}
