package com.bixww.ss.service.impl;

import com.bixww.ss.convert.SsMessageHistoryConvert;
import com.bixww.ss.dao.SsMessageHistoryDao;
import com.bixww.ss.dto.SsMessageHistoryDto;
import com.bixww.ss.mapper.SsMessageHistoryMapper;
import com.bixww.ss.query.SsMessageQuery;
import com.bixww.ss.query.SsQuery;
import com.bixww.ss.service.SsMessageHistoryService;
import com.bixww.xcommon.util.DateUtils;
import com.bixww.xcommon.util.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class SsMessageHistoryServiceImpl implements SsMessageHistoryService {

    @Autowired
    private SsMessageHistoryMapper mapper;

    @Autowired
    private SsMessageHistoryDao ssMessageHistoryDao;

    @Override
    public List<SsMessageHistoryDto> list(SsMessageQuery query) {
        String startDate = query.getStartDate();
        String endDate = query.getEndDate();
        if(StringUtils.isBlank(startDate)){
            query.setStartDate(DateUtils.formatDateTime(DateUtils.getDay8h(DateUtils.yesterday())));
        }
        if(StringUtils.isBlank(endDate)){
            query.setEndDate(DateUtils.formatDateTime(new Date()));
        }

        // TODO 遂宁(德阳)和潼南这个表字段有差异, 需要统一
        // TODO 在遂宁查询正常, 在潼南报错
        // 遂宁/德阳
        List<SsMessageHistoryDto> list = ssMessageHistoryDao.list(query);
        // 潼南
        // List<SsMessageHistoryDto> list = ssMessageHistoryDao.listTn(query);
        // return SsMessageHistoryConvert.INSTANCE.convert(mapper.list(query));
        return list;
    }
}
