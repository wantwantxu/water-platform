package com.bixww.sl.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.bixww.xcommon.cache.HotCacheService;
import com.bixww.xcommon.util.HotKeyUtils;
import com.bixww.sl.dao.StRsvrRDao;
import com.bixww.sl.dto.LatestRsvrDto;
import com.bixww.sl.dto.StRsvrRDto;
import com.bixww.sl.mapper.StRsvrRMapper;
import com.bixww.sl.query.RsvrQueryParam;
import com.bixww.sl.service.StRsvrRService;
import com.bixww.sl.util.TimeRangeDefaultUtils;
import com.fasterxml.jackson.core.type.TypeReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * @author water-platform
 * @description 水库水情表ServiceImpl
 * @date 2021-03-20 10:10:57
 */
@Service
public class StRsvrRServiceImpl implements StRsvrRService {
    private static final String NS_RSVR_LATEST = "rsvr_latest";

    @Autowired
    private StRsvrRMapper stRsvrRMapper;
    @Autowired
    private StRsvrRDao stRsvrRDao;
    @Autowired
    private HotCacheService hotCacheService;

    @Override
    public List<StRsvrRDto> listHistoricalData(RsvrQueryParam param) {
        return stRsvrRDao.listHistoricalData(TimeRangeDefaultUtils.fillDefaultTimeRange(
                param,
                RsvrQueryParam::new,
                RsvrQueryParam::getStartDate,
                RsvrQueryParam::setStartDate,
                RsvrQueryParam::getEndDate,
                RsvrQueryParam::setEndDate
        ));
    }

    /**
     * Default range: end=now when missing; start=08:00 today or 08:00 yesterday when missing.
     */
    public List<LatestRsvrDto> getLatestByStation(RsvrQueryParam param) {
        RsvrQueryParam normalized = TimeRangeDefaultUtils.fillDefaultTimeRange(
                param,
                RsvrQueryParam::new,
                RsvrQueryParam::getStartDate,
                RsvrQueryParam::setStartDate,
                RsvrQueryParam::getEndDate,
                RsvrQueryParam::setEndDate
        );

        String key = buildLatestKey(normalized);
        return hotCacheService.getOrLoad(
            NS_RSVR_LATEST,
            key,
            new TypeReference<List<LatestRsvrDto>>() {},
            () -> stRsvrRDao.getLatestByStation(normalized)
        );
    }


    /**
     * 根据测站编码获取最新的一条水库报汛记录（含出库流量默认值处理）
     * @param stcd 测站编码
     * @return LatestRsvrDto 对象，若无数据则返回 null
     */
    public LatestRsvrDto getLatestByStcd(String stcd) {
        if (StrUtil.isBlank(stcd)) {
            return null;
        }

        RsvrQueryParam param = new RsvrQueryParam();
        param.setStcdList(Collections.singletonList(stcd));

        List<LatestRsvrDto> list = this.getLatestByStation(param);

        // 仅负责安全地取出第一条记录，不干涉具体数值
        return Optional.ofNullable(list)
                .filter(CollectionUtil::isNotEmpty)
                .map(l -> l.get(0))
                .orElse(null);
    }

    private String buildLatestKey(RsvrQueryParam param) {
        String raw = new StringBuilder(128)
                .append("stcd=").append(HotKeyUtils.sortedJoin(param.getStcdList()))
                .append("|sttp=").append(HotKeyUtils.sortedJoin(param.getSttpList()))
                .append("|stnm=").append(HotKeyUtils.val(param.getStnm()))
                .append("|addvcd=").append(HotKeyUtils.val(param.getAddvcd()))
                .append("|start=").append(HotKeyUtils.val(param.getStartDate()))
                .append("|end=").append(HotKeyUtils.val(param.getEndDate()))
                .append("|orderBy=").append(HotKeyUtils.val(param.getOrderBy()))
                .append("|limit=").append(HotKeyUtils.val(param.getLimit()))
                .append("|offset=").append(HotKeyUtils.val(param.getOffset()))
                .toString();
        return HotKeyUtils.digest(raw);
    }

}
