package com.bixww.forecast.stationstatus.service.impl;

import com.bixww.forecast.stationstatus.dto.StationDataStatusDTO;
import com.bixww.forecast.stationstatus.mapper.StationStatusMapper;
import com.bixww.forecast.stationstatus.query.StationDataStatusQuery;
import com.bixww.forecast.stationstatus.service.StationDataStatusService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 电站数据存在状态服务实现。
 */
@Service
public class StationDataStatusServiceImpl implements StationDataStatusService {
    /** 电站数据存在状态默认查询近 24 小时。 */
    private static final int DEFAULT_RECENT_HOURS = 24;
    /** 默认测站类型，未传时按水电站查询。 */
    private static final String DEFAULT_STATION_TYPE = "RR";
    /** 低流量报警默认阈值。 */
    private static final double DEFAULT_LOW_FLOW_THRESHOLD = 10D;

    @Autowired
    private StationStatusMapper stationStatusMapper;

    /**
     * 查询电站近时段内是否存在实测数据。
     *
     * @author 徐旺旺
     * @since 2026/4/10 00:00
     * @param query 查询参数
     * @return java.util.List
     */
    @Override
    public List<StationDataStatusDTO> getStationDataStatus(StationDataStatusQuery query) {
        if (query == null) {
            query = new StationDataStatusQuery();
        }
        int recentHours = query.getRecentHours() != null ? query.getRecentHours() : DEFAULT_RECENT_HOURS;
        if (recentHours <= 0) {
            throw new IllegalArgumentException("recentHours must be greater than 0");
        }

        String stcd = query.getStcd() != null ? query.getStcd().trim() : null;
        List<String> sttpList = normalizeStationTypes(query.getSttpList());
        LocalDateTime endTime = LocalDateTime.now().withMinute(0).withSecond(0).withNano(0);
        LocalDateTime startTime = endTime.minusHours(recentHours);

        List<StationDataStatusDTO> resultList = stationStatusMapper.selectLatestStationStatus(stcd, sttpList, startTime, endTime);
        for (StationDataStatusDTO result : resultList) {
            boolean dataExists = result.getLatestDataTime() != null && !result.getLatestDataTime().trim().isEmpty();
            boolean lowFlowAlarm = result.getLatestFlow() != null && result.getLatestFlow() < DEFAULT_LOW_FLOW_THRESHOLD;
            result.setDataExists(dataExists);
            result.setAlarm(!dataExists || lowFlowAlarm);
            if (!dataExists) {
                result.setAlarmMessage("近查询窗口内无实测数据");
            } else if (lowFlowAlarm) {
                result.setAlarmMessage("最新流量低于阈值10");
            } else {
                result.setAlarmMessage(null);
            }
        }
        return resultList;
    }

    private List<String> normalizeStationTypes(List<String> sttpList) {
        if (sttpList == null || sttpList.isEmpty()) {
            return Collections.singletonList(DEFAULT_STATION_TYPE);
        }

        List<String> normalizedList = new ArrayList<String>();
        for (String sttp : sttpList) {
            if (sttp == null || sttp.trim().isEmpty()) {
                continue;
            }
            String trimmed = sttp.trim();
            if ("电站".equals(trimmed) || "水电站".equals(trimmed)) {
                normalizedList.add(DEFAULT_STATION_TYPE);
            } else {
                normalizedList.add(trimmed);
            }
        }
        return normalizedList.isEmpty() ? Collections.singletonList(DEFAULT_STATION_TYPE) : normalizedList;
    }
}