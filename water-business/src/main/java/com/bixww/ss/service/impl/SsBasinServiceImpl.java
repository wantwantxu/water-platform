package com.bixww.ss.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.bixww.ss.dao.SsBasinRainfallDao;
import com.bixww.ss.dto.SsBasinAreaRainfallDto;
import com.bixww.ss.dto.SsBasinStationRainDto;
import com.bixww.ss.mapper.SsBasinMapper;
import com.bixww.ss.model.SsBasin;
import com.bixww.ss.query.SsBasinAreaRainQuery;
import com.bixww.ss.query.SsBasinQuery;
import com.bixww.ss.service.SsBasinService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Service
public class SsBasinServiceImpl implements SsBasinService {

    @Resource
    private SsBasinMapper mapper;

    @Resource
    private SsBasinRainfallDao ssBasinRainfallDao;

    @Override
    public int insert(SsBasinQuery query) {
        SsBasin basin = new SsBasin();
        BeanUtils.copyProperties(query, basin);
        basin.setId(StringUtils.hasText(query.getId()) ? query.getId() : genId());
        if (basin.getBasinLevel() == null) {
            basin.setBasinLevel(1);
        }
        LocalDateTime now = LocalDateTime.now();
        basin.setCreateTime(now);
        basin.setUpdateTime(now);
        return mapper.insert(basin);
    }

    @Override
    public int delete(String id) {
        return mapper.deleteById(id);
    }

    @Override
    public int deleteMultiple(List<String> ids) {
        if (CollectionUtils.isEmpty(ids)) {
            return 0;
        }
        return mapper.deleteBatchIds(ids);
    }

    @Override
    public int update(SsBasinQuery query) {
        if (!StringUtils.hasText(query.getId())) {
            return 0;
        }
        SsBasin basin = new SsBasin();
        BeanUtils.copyProperties(query, basin);
        basin.setUpdateTime(LocalDateTime.now());
        return mapper.updateById(basin);
    }

    @Override
    public List<SsBasin> list(SsBasinQuery query) {
        LambdaQueryWrapper<SsBasin> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StringUtils.hasText(query.getId()), SsBasin::getId, query.getId())
                .eq(StringUtils.hasText(query.getParentId()), SsBasin::getParentId, query.getParentId())
                .eq(StringUtils.hasText(query.getAreaCode()), SsBasin::getAreaCode, query.getAreaCode())
                .eq(query.getBasinLevel() != null, SsBasin::getBasinLevel, query.getBasinLevel())
                .like(StringUtils.hasText(query.getBasinCode()), SsBasin::getBasinCode, query.getBasinCode())
                .like(StringUtils.hasText(query.getBasinName()), SsBasin::getBasinName, query.getBasinName())
                .orderByAsc(SsBasin::getBasinCode);
        return mapper.selectList(wrapper);
    }

    @Override
    public List<SsBasin> searchByKeyword(String keyword) {
        LambdaQueryWrapper<SsBasin> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            String trimmedKeyword = keyword.trim();
            wrapper.and(w -> w.like(SsBasin::getBasinCode, trimmedKeyword)
                    .or()
                    .like(SsBasin::getBasinName, trimmedKeyword));
        }
        wrapper.orderByAsc(SsBasin::getBasinCode);
        wrapper.last("LIMIT 50");
        return mapper.selectList(wrapper);
    }

    @Override
    public SsBasin detail(String id) {
        return mapper.selectById(id);
    }

    @Override
    public List<SsBasinAreaRainfallDto> calcAreaRainfall(SsBasinAreaRainQuery query) {
        if (query == null || !StringUtils.hasText(query.getBasinId())) {
            return Collections.emptyList();
        }
        List<Integer> durations = normalizeDurations(query.getDurationHours());
        if (durations.isEmpty()) {
            return Collections.emptyList();
        }
        SsBasin basin = mapper.selectById(query.getBasinId());
        if (basin == null) {
            return Collections.emptyList();
        }

        LocalDateTime endTime = query.getEndTime() == null ? LocalDateTime.now() : query.getEndTime();
        List<SsBasinAreaRainfallDto> result = new ArrayList<>();
        for (Integer durationHour : durations) {
            List<SsBasinStationRainDto> stationRows = ssBasinRainfallDao
                    .listStationRainByDuration(query.getBasinId(), durationHour, endTime);

            SsBasinAreaRainfallDto row = new SsBasinAreaRainfallDto();
            row.setBasinId(basin.getId());
            row.setBasinCode(basin.getBasinCode());
            row.setBasinName(basin.getBasinName());
            row.setDurationHour(durationHour);
            row.setAreaRainfall(calcWeightedRainfall(stationRows));
            result.add(row);
        }
        return result;
    }

    private BigDecimal calcWeightedRainfall(List<SsBasinStationRainDto> stationRows) {
        if (CollectionUtils.isEmpty(stationRows)) {
            return BigDecimal.ZERO;
        }
        BigDecimal total = BigDecimal.ZERO;
        for (SsBasinStationRainDto stationRow : stationRows) {
            BigDecimal weight = stationRow.getWeightValue() == null ? BigDecimal.ZERO : stationRow.getWeightValue();
            BigDecimal rain = stationRow.getStationRain() == null ? BigDecimal.ZERO : stationRow.getStationRain();
            total = total.add(weight.multiply(rain));
        }
        return total.setScale(3, RoundingMode.HALF_UP);
    }

    private List<Integer> normalizeDurations(List<Integer> durationHours) {
        if (CollectionUtils.isEmpty(durationHours)) {
            return Collections.emptyList();
        }
        List<Integer> result = new ArrayList<>();
        for (Integer hour : durationHours) {
            if (hour != null && hour > 0 && !result.contains(hour)) {
                result.add(hour);
            }
        }
        Collections.sort(result);
        return result;
    }

    private String genId() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
