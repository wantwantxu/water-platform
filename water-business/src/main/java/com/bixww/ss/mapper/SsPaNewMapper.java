package com.bixww.ss.mapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.ss.model.SsPa;
import com.bixww.ss.model.SsPaNew;
import com.bixww.ss.query.SsPaQuery;
import com.bixww.xcommon.util.StringUtils;
import java.util.List;

public interface SsPaNewMapper extends BaseMapper<SsPaNew> {
    default List<SsPaNew> list(SsPaQuery query){
        String stnm=query.getStnm();
        String stcd=query.getStcd();
        String tm=query.getTm();
        String projectId=query.getProjectId();

        String startDate=query.getStartDate();
        String endDate=query.getEndDate();

        QueryWrapper queryWrapper = new QueryWrapper<SsPa>();
        if (StringUtils.isNotBlank(stnm)) {
            queryWrapper.like("STNM", stnm);
        }
        if (StringUtils.isNotBlank(stcd)) {
            queryWrapper.eq("STCD", stcd);
        }

        if (StringUtils.isNotBlank(tm)) {
            queryWrapper.like("TM", tm);
        }

        if (StringUtils.isNotBlank(projectId)) {
            queryWrapper.eq("PROJECT_ID", projectId);
        }

        if(StringUtils.isNotBlank(startDate)&&StringUtils.isNotBlank(endDate)){
            queryWrapper.ge("TM", startDate);
            queryWrapper.le("TM", endDate);
        }

       // queryWrapper.orderByDesc("ID");
         queryWrapper.orderByAsc("TM");
       //  queryWrapper.orderByDesc("TM");
        return selectList(queryWrapper);
    }
}
