package com.bixww.duty.service.impl;

import com.bixww.duty.mapper.SsExternalTransferLogMapper;
import com.bixww.duty.model.SsExternalTransferLog;
import com.bixww.duty.query.ExternalTransferConfigQuery;
import com.bixww.duty.service.SsExternalTransferLogService;
import com.bixww.xcommon.vo.IPage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
public class SsExternalTransferLogServiceImpl implements SsExternalTransferLogService {
    @Autowired
    private SsExternalTransferLogMapper mapper;

    @Override
    public void save(SsExternalTransferLog ssExternalTransferLog) {
        mapper.insert(ssExternalTransferLog);
    }

    @Override
    public SsExternalTransferLog getLatestMessage(String stcd, String startTime) {
        return mapper.getLatestMessage(stcd, startTime);
    }

    @Override
    public IPage<SsExternalTransferLog> list(ExternalTransferConfigQuery query) {
        return mapper.list(query);
    }

}
