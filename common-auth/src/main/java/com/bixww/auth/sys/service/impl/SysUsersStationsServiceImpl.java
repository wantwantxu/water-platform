package com.bixww.auth.sys.service.impl;

import com.alibaba.excel.util.StringUtils;
import com.bixww.auth.sys.dao.SysUsersStationsDao;
import com.bixww.auth.sys.dto.SysUsersStationsDto;
import com.bixww.auth.sys.mapper.SysUsersStationsMapper;
import com.bixww.auth.sys.model.SysUsersStations;
import com.bixww.auth.sys.query.SysUsersStationsQuery;
import com.bixww.auth.sys.service.SysUsersStationsService;
import com.bixww.xcommon.util.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class SysUsersStationsServiceImpl implements SysUsersStationsService {

    @Autowired
    private SysUsersStationsMapper mapper;
    @Autowired
    private SysUsersStationsDao dao;


    @Override
    public List<SysUsersStationsDto> list(SysUsersStationsQuery query) {
        return dao.list(query);
    }

    @Override
    public List<SysUsersStations> listSelect(SysUsersStationsQuery query) {
        return mapper.listSelect(query);
    }

    @Override
    public int deleteById(SysUsersStationsQuery query) {
        return mapper.deleteById(query.getId());
    }

    @Override
    public int insert(SysUsersStations query) {

        if(StringUtils.isEmpty(query.getTm())){
            String time = DateUtils.now();
            query.setTm(time);
        }
        return mapper.insert(query);
    }

    @Override
    public int updateById(SysUsersStations query) {
        return mapper.updateById(query);
    }

    @Override
    public int deleteMultiple(ArrayList<String> list) {
        if (list != null && list.size() > 0) {
            return mapper.deleteBatchIds(list);
        } else {
            return 1;
        }
    }
}
