package com.bixww.ss.mapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.ss.model.SsPaBsnmStcd;
import com.bixww.ss.query.SsPaQuery;
import com.bixww.xcommon.util.StringUtils;
import com.bixww.xcommon.vo.Page;
import java.util.List;

public interface SsPaBsnmStcdMapper extends BaseMapper<SsPaBsnmStcd> {
    default Page<SsPaBsnmStcd> list(Page<SsPaBsnmStcd> page, SsPaQuery query){



        //流域Id
        String bsnmId= query.getBsnmId();

        QueryWrapper queryWrapper = new QueryWrapper<SsPaBsnmStcd>();

        if (StringUtils.isNotBlank(bsnmId)) {
            queryWrapper.eq("BSNM_ID",bsnmId);
        }

        queryWrapper.orderByAsc("ID");

        return selectPage(page, queryWrapper);

    }

    default List<SsPaBsnmStcd> list(SsPaBsnmStcd query){
        String  id=query.getId();
        //流域Id
        String bsnmId= query.getBsnmId();

        QueryWrapper queryWrapper = new QueryWrapper<SsPaBsnmStcd>();

        if (StringUtils.isNotBlank(id)) {
            queryWrapper.eq("ID",id);
        }
        if (StringUtils.isNotBlank(bsnmId)) {
            queryWrapper.eq("BSNM_ID",bsnmId);
        }

        queryWrapper.orderByAsc("ID");

        return selectList(queryWrapper);

    }
}
