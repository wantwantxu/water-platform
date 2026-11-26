package com.bixww.threshold.service;

import com.bixww.threshold.model.SsConfigExternalTransfer;
import com.bixww.duty.query.ExternalTransferConfigQuery;

import java.util.List;

public interface SsConfigExternalTransferService {
    int delete(Integer id);
    int save(SsConfigExternalTransfer ssConfigExternalTransfer);
    int saveOrUpdate(SsConfigExternalTransfer ssConfigExternalTransfer);

    List<SsConfigExternalTransfer> listEnable(Integer sendFrequency);

    List<SsConfigExternalTransfer> list(ExternalTransferConfigQuery query);
}
