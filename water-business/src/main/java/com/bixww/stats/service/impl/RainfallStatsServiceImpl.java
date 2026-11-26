package com.bixww.stats.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.bixww.sl.query.RainfallDataQuery;
import com.bixww.sl.query.StationTimeSeriesQuery;
import com.bixww.sl.query.TopRainStationQuery;
import com.bixww.stats.dao.RainfallStatsDao;
import com.bixww.stats.dto.*;
import com.bixww.sl.model.StPptnR;
import com.bixww.sl.query.StationTypeRainfallQuery;
import com.bixww.sl.service.StPptnRService;
import com.bixww.stats.mapper.RainfallStatsMapper;
import com.bixww.stats.service.RainfallStatsService;
import com.bixww.stats.vo.RainTotalVO;
import com.bixww.xcommon.util.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class RainfallStatsServiceImpl implements RainfallStatsService {
    @Autowired
    private StPptnRService stPptnRService;
    @Resource
    private RainfallStatsMapper rainfallStatsMapper;
    @Resource
    private RainfallStatsDao rainfallStatsDao;

    /**
     * 得到站点的到报率
     * @return
     */
    @Override
    public List<RainfallDistributionDTO> listRainfallDistribution() {
        // 1. 执行基础SQL查询
        Date endTime = new Date();
        Date startTime = new Date(endTime.getTime() - 24 * 60 * 60 * 1000);

        StationTypeRainfallQuery query = new StationTypeRainfallQuery();
        query.setStartDate(DateUtils.toLocalDateTime(startTime));
        query.setEndDate(DateUtils.toLocalDateTime(endTime));
        List<StationRainDto> stationRainDtoList = listCumulativeRainByStation(query);

        // 2. 初始化区间统计Map
        Map<String, Integer> intensityMap = new LinkedHashMap<>();
        String[] ranges = {"无数据", "0mm", "0.1-10mm", "10-25mm", "25-50mm", "50-100mm", "100-250mm", "≥250mm"};
        Arrays.stream(ranges).forEach(r -> intensityMap.put(r, 0));

        // 3. 分类统计
        for (StationRainDto data : stationRainDtoList) {
            String range = classifyRainfall(data.getRain());
            intensityMap.put(range, intensityMap.getOrDefault(range, 0) + 1);
        }

        // 4. 转换为DTO列表
        return intensityMap.entrySet().stream()
                .map(e -> new RainfallDistributionDTO(
                        e.getKey(),
                        e.getValue(),
                        Math.round(e.getValue() * 10000.0 / stationRainDtoList.size()) / 100.0
                ))
                .sorted(Comparator.comparingInt(dto -> getRangeOrder(dto.getRange())))
                .collect(Collectors.toList());
    }

    @Override
    // 在 Service 中处理映射
    public List<RainTotalVO> getBatchAccumulatedRainVO(List<String> stcds, LocalDateTime start, LocalDateTime end) {
        QueryWrapper<StPptnR> wrapper = new QueryWrapper<>();
        // 优先 intv=1，无值再累加 intv=0.05，禁止混加
        wrapper.select("stcd",
                        "COALESCE(SUM(CASE WHEN intv = 1 THEN drp END), SUM(CASE WHEN intv = 0.05 THEN drp END), 0) as total_drp")
                .in("stcd", stcds)
                .between("tm", start, end)
                .in("intv", 1, 0.05)
                .groupBy("stcd");

        List<Map<String, Object>> maps = rainfallStatsMapper.selectMaps(wrapper);

        // 将 Map 转换为干净的 Java 对象
        return maps.stream().map(map -> {
            RainTotalVO vo = new RainTotalVO();
            vo.setStcd(String.valueOf(map.get("stcd")));
            Object drpVal = map.get("total_drp") != null ? map.get("total_drp") : map.get("total_drp".toLowerCase());
            vo.setTotalDrp(drpVal != null ? new BigDecimal(drpVal.toString()) : BigDecimal.ZERO);
            return vo;
        }).collect(Collectors.toList());
    }

    // 降雨量分类逻辑
    private String classifyRainfall(Double rainfall) {
        if (rainfall == null) return "无数据";
        if (rainfall == 0) return "0mm";
        if (rainfall < 10) return "0.1-10mm";
        if (rainfall < 25) return "10-25mm";
        if (rainfall < 50) return "25-50mm";
        if (rainfall < 100) return "50-100mm";
        if (rainfall < 250) return "100-250mm";
        return "≥250mm";
    }

    // 区间排序逻辑
    private int getRangeOrder(String range) {
        switch (range) {
            case "无数据":
                return 0;
            case "0mm":
                return 1;
            case "0.1-10mm":
                return 2;
            case "10-25mm":
                return 3;
            case "25-50mm":
                return 4;
            case "50-100mm":
                return 5;
            case "100-250mm":
                return 6;
            case "≥250mm":
                return 7;
            default:
                return 8;
        }
    }


    @Override
    public List<StationDailyRainDto> getDailyRainByDate(String stcd, LocalDate date) {
        // 业务定义：查今天的日雨量，就是取今天 08:00:00 的那条记录
        // 为了兼容性，范围设为 08:00:00 到 08:00:00
        LocalDateTime dateTime = date.atTime(8, 0, 0);

        return rainfallStatsDao.getDailyRainByTimeRange(stcd, dateTime, dateTime);
    }

    @Override
    public List<StationDailyRainDto> getDailyRainByTimeRange(String stcd, LocalDateTime startTime, LocalDateTime endTime) {
        // 外部传入的已经是具体的 LocalDateTime（例如 2023-10-01 08:00 至 2023-10-31 08:00）
        // 直接透传给 DAO 层，SQL 会自动通过 CAST(tm AS time) = '08:00:00' 过滤出期间所有的早8点数据
        return rainfallStatsDao.getDailyRainByTimeRange(stcd, startTime, endTime);
    }


    @Override
    public List<HourDrpDto> getHourlyCumulative(RainfallDataQuery query) {
        return rainfallStatsDao.listHourlyCumulativeByStation(query);
    }

    @Override
    public List<StationHourDrpDto> getHourlySumByIntervals(StationTimeSeriesQuery query) {
        return rainfallStatsDao.listHourlySumByStationForIntervals(query);
    }

    @Override
    public List<StationRainDto> getTopRainStations(TopRainStationQuery query) {
        return rainfallStatsDao.listTopRainStations(query);
    }


    @Override
    public List<List<StationRainDto>> getRainByIntervals(TopRainStationQuery query) {
        return rainfallStatsDao.listRainByStationAndIntervals(query);
    }

    @Override
    public List<StationRainDto> listCumulativeRainByStation(StationTypeRainfallQuery query) {
        return rainfallStatsDao.listCumulativeRainByStation(query);
    }

    @Override
    public List<AreaRainfallDto> listAreaRainfall(com.bixww.stats.query.AreaRainfallQuery query) {
        if (query == null || query.getStartDate() == null || query.getEndDate() == null) {
            return Collections.emptyList();
        }
        String dim = query.getDim() == null ? "" : query.getDim().trim().toLowerCase();
        switch (dim) {
            case "rvnm":
            case "river":
                return rainfallStatsDao.listAreaRainByRvnm(query);
            case "basin":
                return rainfallStatsDao.listAreaRainByBasin(query);
            case "addvcd":
            case "area":
            default:
                return rainfallStatsDao.listAreaRainByAddvcd(query);
        }
    }
}
