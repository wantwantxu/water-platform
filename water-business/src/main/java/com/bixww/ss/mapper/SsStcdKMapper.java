package com.bixww.ss.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.ss.model.SsStationK;
import com.bixww.ss.query.SsStcdQuery;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.bixww.xcommon.util.StringUtils;
import java.util.List;

public interface SsStcdKMapper extends BaseMapper<SsStationK> {

    default List<SsStationK> list(SsStcdQuery query){
        String stnm=query.getStnm();
        String stcd=query.getStcd();
        String tm=query.getTm();
        QueryWrapper queryWrapper = new QueryWrapper<SsStationK>();
        if (StringUtils.isNotBlank(stnm)) {
            queryWrapper.like("STNM", stnm);
        }
        if (StringUtils.isNotBlank(stcd)) {
            queryWrapper.eq("STCD", stcd);
        }

        if (StringUtils.isNotBlank(tm)) {
            queryWrapper.like("TM", tm);
        }
        queryWrapper.orderByDesc("ID");
       // queryWrapper.orderByAsc("ID");

        return selectList(queryWrapper);
    }
}
