package com.bixww.ss.mapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.ss.model.SspaArea;
import com.bixww.ss.query.SsPaQuery;
import com.bixww.xcommon.util.StringUtils;
import java.util.List;

public interface SspaAreaMapper extends BaseMapper<SspaArea> {

    default List<SspaArea> list(SsPaQuery query){

        Integer id=query.getId();
        //流域Id
        String bsnmId= query.getBsnmId();
        //方案id
        String projectId=query.getProjectId();

        QueryWrapper queryWrapper = new QueryWrapper<SspaArea>();

        if (id!=null) {
            queryWrapper.eq("ID",id);
        }

        if (StringUtils.isNotBlank(bsnmId)) {
            queryWrapper.eq("BSNM_ID",bsnmId);
        }
        if (StringUtils.isNotBlank(projectId)) {
            queryWrapper.eq("PROJECT_ID", projectId);
        }

        queryWrapper.orderByAsc("ID");

        return selectList(queryWrapper);

    }




}
