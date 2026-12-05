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
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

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
    @Transactional(rollbackFor = Exception.class)
    public int insert(String userId, String[] stcds) {
        Set<String> normalized = normalize(stcds);
        if (StringUtils.isBlank(userId) || normalized.isEmpty()) {
            return 0;
        }
        return usersStationsDao.insertBatch(userId, normalized, WxUserStationStatus.NOT_APPROVE.getStatus());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int delete(String userId, String[] stcds) {
        Set<String> normalized = normalize(stcds);
        if (StringUtils.isBlank(userId) || normalized.isEmpty()) {
            return 0;
        }
        return usersStationsDao.deleteByStcds(userId, normalized);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int approve(String... stcds) {
        Set<String> normalized = normalize(stcds);
        if (normalized.isEmpty()) {
            return 0;
        }
        return usersStationsDao.approveByStcds(normalized, WxUserStationStatus.APPROVED.getStatus());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int batchApprove(String... stcds) {
        return approve(stcds);
    }

    private Set<String> normalize(String[] stcds) {
        if (stcds == null) {
            return new LinkedHashSet<>();
        }
        Set<String> result = new LinkedHashSet<>();
        for (String stcd : Arrays.asList(stcds)) {
            if (StringUtils.isNotBlank(stcd)) {
                result.add(stcd.trim());
            }
        }
        return result;
    }
}
