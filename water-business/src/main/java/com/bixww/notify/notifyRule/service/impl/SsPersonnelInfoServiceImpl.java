package com.bixww.notify.notifyRule.service.impl;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.bixww.notify.notifyRule.dao.SsPersonnelInfoDao;
import com.bixww.notify.notifyRule.mapper.SsPersonnelInfoMapper;
import com.bixww.notify.notifyRule.model.SsPersonnelInfo;
import com.bixww.notify.notifyRule.query.PersonnelInfoQuery;
import com.bixww.notify.notifyRule.service.SsPersonnelInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class SsPersonnelInfoServiceImpl implements SsPersonnelInfoService {
    @Autowired
    private SsPersonnelInfoMapper mapper;//SsReliefGoodsMapper
    @Autowired
    private SsPersonnelInfoDao dao;

    @Override
    public SsPersonnelInfo getByNameAndPhone(String name, String phone) {
        return mapper.selectOne(new LambdaQueryWrapper<SsPersonnelInfo>()
                .eq(SsPersonnelInfo::getFullName, name)
                .eq(SsPersonnelInfo::getTel, phone)
                .last("LIMIT 1"));
    }

    @Override
    public List<SsPersonnelInfo> list(PersonnelInfoQuery query) {
        return mapper.list(query);
    }

    @Override
    public SsPersonnelInfo get(Integer id) {
        return mapper.selectById(id);
    }

    @Override
    public int save(SsPersonnelInfo staff) {
        return mapper.insert(staff);
    }

    @Override
    public int update(SsPersonnelInfo staff) {
        return mapper.updateById(staff);
    }

    @Override
    public int delete(Integer id) {
        return mapper.deleteById(id);
    }
}
