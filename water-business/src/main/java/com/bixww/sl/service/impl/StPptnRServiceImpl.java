package com.bixww.sl.service.impl;

import com.bixww.xcommon.cache.HotCacheService;
import com.bixww.xcommon.util.HotKeyUtils;
import com.bixww.sl.dao.StPptnRDao;
import com.bixww.sl.dto.*;
import com.bixww.sl.query.DailyRainRangeQuery;
import com.bixww.sl.query.CumulativeRainQuery;
import com.bixww.sl.query.RainfallDataQuery;
import com.bixww.sl.query.StationTimeSeriesQuery;
import com.bixww.sl.query.TopRainStationQuery;
import com.bixww.sl.service.StPptnRService;
import com.bixww.sl.util.TimeRangeDefaultUtils;
import com.bixww.stats.dto.StationRainDto;
import com.fasterxml.jackson.core.type.TypeReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * @description 降水量表Service实现类
 * @author water-platform
 * @date 2021-03-20
 */
@Service
public class StPptnRServiceImpl implements StPptnRService {

    private static final String NS_RAIN_LATEST_INSTANT = "rain_latest_instant";
    private static final String NS_RAIN_LATEST = "rain_latest";

    @Autowired
    private StPptnRDao stPptnRDao;
    @Autowired
    private HotCacheService hotCacheService;

    public StPptnRServiceImpl(StPptnRDao stPptnRDao) {
        this.stPptnRDao = stPptnRDao;
    }

    @Override
    public List<StationRainDto> listLatestInstantRain(StationTimeSeriesQuery query) {
        StationTimeSeriesQuery normalized = TimeRangeDefaultUtils.fillDefaultTimeRange(
                query,
                StationTimeSeriesQuery::new,
                StationTimeSeriesQuery::getStartDate,
                StationTimeSeriesQuery::setStartDate,
                StationTimeSeriesQuery::getEndDate,
                StationTimeSeriesQuery::setEndDate
        );

        String key = buildStationTimeSeriesKey(normalized);
        List<StationRainDto> result = hotCacheService.getOrLoad(
            NS_RAIN_LATEST_INSTANT,
            key,
            new TypeReference<List<StationRainDto>>() {},
            () -> stPptnRDao.listLatestInstantRain(normalized)
        );
        return result == null ? Collections.emptyList() : result;
    }

    @Override
    public List<StPptnRDto> listHistoricalData(RainfallDataQuery query) {
        return stPptnRDao.listHistoricalData(TimeRangeDefaultUtils.fillDefaultTimeRange(
                query,
                RainfallDataQuery::new,
                RainfallDataQuery::getStartDate,
                RainfallDataQuery::setStartDate,
                RainfallDataQuery::getEndDate,
                RainfallDataQuery::setEndDate
        ));
    }

    @Override
    public int saveBatchRain(List<StPptnRDto> list) {
        int affected = stPptnRDao.insertBatch(list);
        if (affected > 0) {
            hotCacheService.bumpNamespaceVersion(NS_RAIN_LATEST_INSTANT);
            hotCacheService.bumpNamespaceVersion(NS_RAIN_LATEST);
        }
        return affected;
    }

    @Override
    public List<StPptnRDto> getLatestRain(StationTimeSeriesQuery query) {
        StationTimeSeriesQuery normalized = TimeRangeDefaultUtils.fillDefaultTimeRange(
                query,
                StationTimeSeriesQuery::new,
                StationTimeSeriesQuery::getStartDate,
                StationTimeSeriesQuery::setStartDate,
                StationTimeSeriesQuery::getEndDate,
                StationTimeSeriesQuery::setEndDate
        );

        String key = buildStationTimeSeriesKey(normalized);
        List<StPptnRDto> result = hotCacheService.getOrLoad(
            NS_RAIN_LATEST,
            key,
            new TypeReference<List<StPptnRDto>>() {},
            () -> stPptnRDao.listLatestRainByStation(normalized)
        );
        return result == null ? Collections.emptyList() : result;
    }

    @Override
    public Integer countExceedingThreshold(TopRainStationQuery query) {
        return stPptnRDao.countStationsExceedingThreshold(query);
    }

    @Override
    public java.util.List<StPptnRDto> listTopRainStations(TopRainStationQuery query) {
        return stPptnRDao.listTopRainStations(query);
    }

    @Override
    public List<StPptnRDto> listRainRecords(StationTimeSeriesQuery query) {
        return stPptnRDao.list(query);
    }

    @Override
    public int insertRain(StPptnRDto dto) {
        int affected = stPptnRDao.insertStPptnR(dto);
        if (affected > 0) {
            hotCacheService.bumpNamespaceVersion(NS_RAIN_LATEST_INSTANT);
            hotCacheService.bumpNamespaceVersion(NS_RAIN_LATEST);
        }
        return affected;
    }

    @Override
    public int deleteRain(StationTimeSeriesQuery query) {
        int affected = stPptnRDao.deleteByQuery(query);
        if (affected > 0) {
            hotCacheService.bumpNamespaceVersion(NS_RAIN_LATEST_INSTANT);
            hotCacheService.bumpNamespaceVersion(NS_RAIN_LATEST);
        }
        return affected;
    }

    @Override
    public int updateRain(StPptnRDto dto) {
        int affected = stPptnRDao.updateRainRecord(dto);
        if (affected > 0) {
            hotCacheService.bumpNamespaceVersion(NS_RAIN_LATEST_INSTANT);
            hotCacheService.bumpNamespaceVersion(NS_RAIN_LATEST);
        }
        return affected;
    }

    @Override
    public int countRainRecords(StationTimeSeriesQuery query) {
        return stPptnRDao.countByQuery(query);
    }

    @Override
    public DailyRainRangeResultDto listDailyRainByDateRange(DailyRainRangeQuery query) {
        DailyRainRangeResultDto result = new DailyRainRangeResultDto();
        DailyRainRangeQuery param = query == null ? new DailyRainRangeQuery() : query;
        LocalDate startDate = param.getStartDate();
        LocalDate endDate = param.getEndDate();

        if (startDate == null || endDate == null || startDate.isAfter(endDate)) {
            result.setDateColumns(Collections.emptyList());
            result.setRows(Collections.emptyList());
            return result;
        }

        List<String> dateColumns = buildDateColumns(startDate, endDate);
        LocalDateTime startTime = startDate.atTime(8, 0);
        LocalDateTime endTime = endDate.atTime(8, 0);

        List<DailyRainPointDto> points = stPptnRDao.listDailyRainByDateRange(startTime, endTime, param.getStnm());
        Map<String, Map<String, Object>> stationRows = new LinkedHashMap<>();

        for (DailyRainPointDto point : points) {
            Map<String, Object> row = stationRows.computeIfAbsent(point.getStcd(), k -> initRow(point, dateColumns));
            row.put(point.getRainDate(), point.getDailyRain() == null ? 0D : point.getDailyRain());
        }

        result.setDateColumns(dateColumns);
        result.setRows(new ArrayList<>(stationRows.values()));
        return result;
    }

    private List<String> buildDateColumns(LocalDate startDate, LocalDate endDate) {
        List<String> columns = new ArrayList<>();
        LocalDate cursor = startDate;
        while (!cursor.isAfter(endDate)) {
            columns.add(cursor.toString());
            cursor = cursor.plusDays(1);
        }
        return columns;
    }

    private Map<String, Object> initRow(DailyRainPointDto point, List<String> dateColumns) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("stcd", point.getStcd());
        row.put("stnm", point.getStnm());
        for (String date : dateColumns) {
            row.put(date, 0D);
        }
        return row;
    }

    @Override
    public List<CumulativeRainStationDto> getCumulativeRainByHours(CumulativeRainQuery query) {
        if (query == null || query.getHours() == null || query.getHours().isEmpty()) {
            return Collections.emptyList();
        }
        List<CumulativeRainDto> flatList = stPptnRDao.getCumulativeRainByHours(query);
        // 按站 pivot：每站一行，小时作为列
        Map<String, CumulativeRainStationDto> stationMap = new LinkedHashMap<>();
        for (CumulativeRainDto flat : flatList) {
            CumulativeRainStationDto station = stationMap.computeIfAbsent(flat.getStcd(), k -> {
                CumulativeRainStationDto dto = new CumulativeRainStationDto();
                dto.setStcd(flat.getStcd());
                dto.setStnm(flat.getStnm());
                return dto;
            });
            station.getRainByHour().put(flat.getHours(), flat.getCumulativeRain());
        }
        return new ArrayList<>(stationMap.values());
    }

    private String buildStationTimeSeriesKey(StationTimeSeriesQuery query) {
        String raw = new StringBuilder(128)
                .append("scope=").append(HotKeyUtils.dataScope())
                .append("|stcd=").append(HotKeyUtils.sortedJoin(query.getStcdList()))
                .append("|sttp=").append(HotKeyUtils.sortedJoin(query.getSttpList()))
                .append("|start=").append(HotKeyUtils.val(query.getStartDate()))
                .append("|end=").append(HotKeyUtils.val(query.getEndDate()))
                .toString();
        return HotKeyUtils.digest(raw);
    }

}
