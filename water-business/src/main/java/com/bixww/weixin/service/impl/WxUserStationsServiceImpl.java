package com.bixww.weixin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bixww.weixin.dao.WxUserStationsDao;
import com.bixww.weixin.enums.WxUserStationStatus;
import com.bixww.weixin.mapper.WxUserStationsMapper;
import com.bixww.weixin.model.WxUserStations;
import com.bixww.weixin.dto.WxUserStationsDto;
import com.bixww.weixin.query.WxUserStationsQuery;
import com.bixww.weixin.service.WxUserStationsService;
import com.bixww.xcommon.util.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class WxUserStationsServiceImpl implements WxUserStationsService {
    @Autowired
    private WxUserStationsMapper usersStationsMapper;
    @Autowired
    private WxUserStationsDao usersStationsDao;

    @Override
    public Page<WxUserStations> listPage(WxUserStationsQuery query) {
        QueryWrapper<WxUserStations> qw = new QueryWrapper<>();
        if (StringUtils.isNotBlank(query.getUserId())) {
            qw.eq("user_id", query.getUserId());
        }
        if (StringUtils.isNotBlank(query.getStcd())) {
            qw.eq("stcd", query.getStcd());
        }
        if (StringUtils.isNotBlank(query.getStatus())) {
            qw.eq("status", query.getStatus());
        }
        qw.orderByDesc("tm");

        Page<WxUserStations> page = new Page<>(query.getCurrent(), query.getSize());
        return usersStationsMapper.selectPage(page, qw);
    }

    @Override
    public List<WxUserStationsDto> listAvailable(WxUserStationsQuery query) {
        return usersStationsDao.listDiffStation(query);
    }

    @Override
    public int insert(String userId, String[] stcds) {
        if (userId == null || stcds == null) return 0;
        int count = 0;
        for (String stcd : stcds) {
            WxUserStationsQuery q = new WxUserStationsQuery();
            q.setUserId(userId);
            q.setStcd(stcd);
            if (!usersStationsMapper.list(q).isEmpty()) continue;

            WxUserStations station = new WxUserStations();
            station.setUserId(userId);
            station.setStcd(stcd);
            station.setStatus(WxUserStationStatus.NOT_APPROVE.getStatus());
            station.setTm(new Date());
            usersStationsMapper.insert(station);
            count++;
        }
        return count;
    }

    @Override
    public int delete(String userId, String[] stcds) {
        if (StringUtils.isBlank(userId) || stcds == null) return 0;
        int result = 0;
        for (String stcd : stcds) {
            WxUserStationsQuery query = new WxUserStationsQuery();
            query.setUserId(userId);
            query.setStcd(stcd);
            result += usersStationsMapper.delete(query);
        }
        return result;
    }

    @Override
    public int approve(String... stcds) {
        if (null == stcds) return 0;
        int result = 0;
        for (String stcd : stcds) {
            WxUserStationsQuery query = new WxUserStationsQuery();
            query.setStcd(stcd);
            List<WxUserStations> list = usersStationsMapper.list(query);
            for (WxUserStations station : list) {
                station.setStatus(WxUserStationStatus.APPROVED.getStatus());
                usersStationsMapper.updateById(station);
                result++;
            }
        }
        return result;
    }

    @Override
    public int batchApprove(String... stcds) {
        return approve(stcds);
    }
}
