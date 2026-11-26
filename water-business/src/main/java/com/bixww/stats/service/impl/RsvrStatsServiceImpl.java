package com.bixww.stats.service.impl;

import com.bixww.sl.conf.Sttp;
import com.bixww.sl.dto.StRsvrRDto;
import com.bixww.sl.query.RsvrQueryParam;
import com.bixww.stats.dao.RsvrStatsDao;
import com.bixww.stats.service.RsvrStatsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author water-platform
 * @description 水库水情表ServiceImpl
 * @date 2021-03-20 10:10:57
 */
@Service
public class RsvrStatsServiceImpl implements RsvrStatsService {
    @Autowired
    private RsvrStatsDao dao;

    /**
     * 超汛限水位水库
     */
    public List<StRsvrRDto> listExceedFloodLimit(RsvrQueryParam param) {
        defaultTimeIfNull(param);
        param.setSttpList(Sttp.reservoirStations());
        return dao.listOutOfFsltdz(param);
    }

    /**
     * 超保证水位水库
     */
    public List<StRsvrRDto> listExceedCheckLevel(RsvrQueryParam param) {
        defaultTimeIfNull(param);
        param.setSttpList(Sttp.reservoirStations());
        return dao.listOutOfCkflz(param);
    }

    /**
     * 同时超保证或汛限（重点关注）
     */
    public List<StRsvrRDto> listExceedAnyLimit(RsvrQueryParam param) {
        defaultTimeIfNull(param);
        param.setSttpList(Sttp.reservoirStations());
        return dao.listStationsExceedCkOrFsltdz(param);
    }


    /**
     * 最新总蓄水量（亿m³）
     */
    public Double getLatestTotalStorage() {
        return dao.getSumWOfLatest();
    }

    // 工具：如果时间为空，默认最近 24 小时
    private void defaultTimeIfNull(RsvrQueryParam param) {
        if (param.getStartDate() == null || param.getEndDate() == null) {
            param.setEndDate(LocalDateTime.now());
            param.setStartDate(param.getEndDate().minusDays(1));
        }
    }
}
