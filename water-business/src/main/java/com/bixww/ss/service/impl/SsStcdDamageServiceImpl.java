package com.bixww.ss.service.impl;

import com.bixww.ss.mapper.SsStcdDamageMapper;
import com.bixww.ss.model.SsStcdDamage;
import com.bixww.ss.query.SsStcdDamageQuery;
import com.bixww.ss.service.SsStcdDamageService;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;
import com.bixww.xcommon.util.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class SsStcdDamageServiceImpl implements SsStcdDamageService {
    @Autowired
    private SsStcdDamageMapper ssStcdDamageMapper;
    @Override
    public List<SsStcdDamage> list(SsStcdDamageQuery ssStcdDamageQuery) {
        QueryWrapperX<SsStcdDamage> ssStcdDamageQueryWrapperX = new QueryWrapperX<>();
        if (StringUtils.isNotBlank(ssStcdDamageQuery.getStnm())){
            ssStcdDamageQueryWrapperX.like("stnm",ssStcdDamageQuery.getStnm());
        }
        if (StringUtils.isNotBlank(ssStcdDamageQuery.getStcd())){
            ssStcdDamageQueryWrapperX.eq("stcd",ssStcdDamageQuery.getStcd());
        }
        if (StringUtils.isNotBlank(ssStcdDamageQuery.getDamageStatus())){
            ssStcdDamageQueryWrapperX.eq("damage_status",ssStcdDamageQuery.getDamageStatus());
        }
        return ssStcdDamageMapper.selectList(ssStcdDamageQueryWrapperX);
    }

    @Override
    public int insert(SsStcdDamageQuery ssStcdDamageQuery) {

        SsStcdDamage ssStcdDamage = new SsStcdDamage();
        ssStcdDamage.setStcd(ssStcdDamageQuery.getStcd());
        ssStcdDamage.setStnm(ssStcdDamageQuery.getStnm());
        ssStcdDamage.setDamageStatus(ssStcdDamageQuery.getDamageStatus());
        int insert;
        try {
            insert = ssStcdDamageMapper.insert(ssStcdDamage);
        }catch (DuplicateKeyException exception){
            // 处理重复键异常
            throw new RuntimeException("数据重复，插入失败。", exception);
        }

        return insert;
    }

    @Override
    public int update(SsStcdDamageQuery ssStcdDamageQuery) {
        String stcd = ssStcdDamageQuery.getStcd();
        String stnm = ssStcdDamageQuery.getStnm();
        String damageStatus = ssStcdDamageQuery.getDamageStatus();
        SsStcdDamage ssStcdDamage = new SsStcdDamage();
        ssStcdDamage.setStcd(stcd);
        ssStcdDamage.setStnm(stnm);
        ssStcdDamage.setDamageStatus(damageStatus);
        return ssStcdDamageMapper.updateById(ssStcdDamage);

    }

    @Override
    public int delete(SsStcdDamageQuery ssStcdDamageQuery) {
        String stcd = ssStcdDamageQuery.getStcd();
        String stnm = ssStcdDamageQuery.getStnm();
        String damageStatus = ssStcdDamageQuery.getDamageStatus();
        SsStcdDamage ssStcdDamage = new SsStcdDamage();
        ssStcdDamage.setStcd(stcd);
        ssStcdDamage.setStnm(stnm);
        ssStcdDamage.setDamageStatus(damageStatus);
        return ssStcdDamageMapper.deleteById(ssStcdDamage);
    }

    @Override
    public int deleteMultiple(ArrayList<String> stcds) {

        return  ssStcdDamageMapper.deleteBatchIds(stcds);
    }
}
