package com.bixww.duty.service.impl;

import com.bixww.duty.dao.SsTelemetryMessageDao;
import com.bixww.duty.service.SsTelemetryMessageService;
import com.bixww.xcommon.util.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
public class SsTelemetryMessageServiceImpl implements SsTelemetryMessageService {
    @Autowired
    private SsTelemetryMessageDao dao;

    @Override
    public String getLatestMessage(String stcd) {
        String startTime = DateUtils.formatDateTime(DateUtils.yesterday());
        String message = dao.getLatestMessage(stcd, startTime);
        return message;
    }
}
