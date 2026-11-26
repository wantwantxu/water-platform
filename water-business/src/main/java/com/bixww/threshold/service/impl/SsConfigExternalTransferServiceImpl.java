package com.bixww.threshold.service.impl;

import com.bixww.threshold.mapper.SsConfigExternalTransferMapper;
import com.bixww.threshold.model.SsConfigExternalTransfer;
import com.bixww.duty.query.ExternalTransferConfigQuery;
import com.bixww.threshold.service.SsConfigExternalTransferService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SsConfigExternalTransferServiceImpl implements SsConfigExternalTransferService {
    @Autowired
    private SsConfigExternalTransferMapper mapper;

    @Override
    public int delete(Integer id) {
        return mapper.deleteById(id);
    }

    @Override
    public int save(SsConfigExternalTransfer ssConfigExternalTransfer) {
        return mapper.insert(ssConfigExternalTransfer);
    }

    @Override
    public int saveOrUpdate(SsConfigExternalTransfer ssConfigExternalTransfer) {
        Integer id = ssConfigExternalTransfer.getId();
        if(null == id) {
            return save(ssConfigExternalTransfer);
        }else{
            return mapper.updateById(ssConfigExternalTransfer);
        }
    }

    @Override
    public List<SsConfigExternalTransfer> listEnable(Integer sendFrequency) {
        ExternalTransferConfigQuery query = new ExternalTransferConfigQuery();
        query.setEnable(1);
        query.setSendFrequency(sendFrequency);
        List<SsConfigExternalTransfer> list = mapper.list(query);
        return list;
    }

    @Override
    public List<SsConfigExternalTransfer> list(ExternalTransferConfigQuery query) {
        List<SsConfigExternalTransfer> list = mapper.list(query);
        return list;
    }

}
