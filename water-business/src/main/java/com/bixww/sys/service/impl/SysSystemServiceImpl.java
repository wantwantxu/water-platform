package com.bixww.sys.service.impl;

import com.bixww.sys.convert.SysSystemConvert;
import com.bixww.sys.dto.SysSystemDto;
import com.bixww.sys.mapper.SysSystemMapper;
import com.bixww.sys.model.SysSystem;
import com.bixww.sys.query.SysSystemQuery;
import com.bixww.sys.service.SysSystemService;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 系统管理ServiceImpl
 */
@Service
public class SysSystemServiceImpl implements SysSystemService {

    @Autowired
    private SysSystemMapper sysSystemMapper;

    @Override
    public List<SysSystem> list(SysSystemQuery query) {
        return sysSystemMapper.list(query);
    }

    @Override
    public List<SysSystem> listAll() {
        return sysSystemMapper.selectList(new QueryWrapperX<SysSystem>()
                .eq("status", 1)
                .orderByAsc("sort"));
    }

    @Override
    public int insert(SysSystemDto sysSystemDto) {
        return sysSystemMapper.insert(SysSystemConvert.INSTANCE.convert(sysSystemDto));
    }

    @Override
    public int delete(SysSystemQuery query) {
        return sysSystemMapper.deleteById(query.getId());
    }

    @Override
    public int deleteMultiple(ArrayList<String> systemList) {
        return sysSystemMapper.deleteMultiple(systemList);
    }

    @Override
    public int update(SysSystemDto sysSystemDto) {
        return sysSystemMapper.updateById(SysSystemConvert.INSTANCE.convert(sysSystemDto));
    }
}
