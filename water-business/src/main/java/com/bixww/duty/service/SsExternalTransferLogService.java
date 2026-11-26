package com.bixww.duty.service;

import com.bixww.duty.model.SsExternalTransferLog;
import com.bixww.duty.query.ExternalTransferConfigQuery;
import com.bixww.xcommon.vo.IPage;

public interface SsExternalTransferLogService {

    void save(SsExternalTransferLog ssExternalTransferLog);
    SsExternalTransferLog getLatestMessage(String stcd, String startTime);

    IPage<SsExternalTransferLog> list(ExternalTransferConfigQuery query);
}
