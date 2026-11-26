package com.bixww.forecast.pa.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.forecast.pa.model.SsPaStationParams;
import com.bixww.forecast.pa.query.SsPaQuery;
import com.bixww.xcommon.util.StringUtils;
import com.bixww.xcommon.vo.Page;

import java.util.List;

public interface SsPaStationParamsMapper extends BaseMapper<SsPaStationParams> {
    default Page<SsPaStationParams> list(Page<SsPaStationParams> page, SsPaQuery query){
        //流域Id
        String bsnmId= query.getBsnmId();

        QueryWrapper queryWrapper = new QueryWrapper<SsPaStationParams>();

        if (StringUtils.isNotBlank(bsnmId)) {
            queryWrapper.eq("BSNM_ID",bsnmId);
        }

        queryWrapper.orderByAsc("ID");

        return selectPage(page, queryWrapper);

    }

    default List<SsPaStationParams> list(SsPaStationParams query){
        String  id=query.getId();
        //流域Id
        String basinId= query.getBasinId();

        QueryWrapper queryWrapper = new QueryWrapper<SsPaStationParams>();

        if (StringUtils.isNotBlank(id)) {
            queryWrapper.eq("id",id);
        }
        if (StringUtils.isNotBlank(basinId)) {
            queryWrapper.eq("basin_id",basinId);
        }
        queryWrapper.orderByAsc("id");

        return selectList(queryWrapper);

    }
}
