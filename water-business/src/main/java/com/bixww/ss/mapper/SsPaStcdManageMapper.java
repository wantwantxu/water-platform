package com.bixww.ss.mapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.ss.model.SsPaStcdManage;
import com.bixww.ss.query.SsPaQuery;
import com.bixww.xcommon.util.StringUtils;
import com.bixww.xcommon.vo.Page;
import java.util.List;

public interface SsPaStcdManageMapper extends BaseMapper<SsPaStcdManage> {

    default List<SsPaStcdManage> list(SsPaQuery query){
        Integer  id=query.getId();
        String projectId=query.getProjectId();
        String stcd=query.getStcd();
        String bsnmId= query.getBsnmId();
        String stnm= query.getStnm();

        QueryWrapper queryWrapper = new QueryWrapper<SsPaStcdManage>();

        if (id!=null) {
            queryWrapper.eq("ID", id);
        }

        if (StringUtils.isNotBlank(stcd)) {
            queryWrapper.eq("STCD", stcd);
        }

        if (StringUtils.isNotBlank(projectId)) {
            queryWrapper.eq("PROJECT_ID", projectId);
        }
        if (StringUtils.isNotBlank(bsnmId)) {
            queryWrapper.eq("BSNM_ID", bsnmId);
        }
        if (StringUtils.isNotBlank(stnm)) {
            queryWrapper.like("STNM", stnm);
        }

         queryWrapper.orderByDesc("ID");
        return selectList(queryWrapper);
    }



    default Page<SsPaStcdManage> list(Page<SsPaStcdManage> page, SsPaQuery query){
        String projectId=query.getProjectId();
        String stcd=query.getStcd();
        String bsnmId= query.getBsnmId();
        String stnm= query.getStnm();

        QueryWrapper queryWrapper = new QueryWrapper<SsPaStcdManage>();

        if (StringUtils.isNotBlank(stcd)) {
            queryWrapper.eq("STCD", stcd);
        }

        if (StringUtils.isNotBlank(projectId)) {
            queryWrapper.eq("PROJECT_ID", projectId);
        }
        if (StringUtils.isNotBlank(bsnmId)) {
            queryWrapper.eq("BSNM_ID", bsnmId);
        }
        if (StringUtils.isNotBlank(stnm)) {
            queryWrapper.like("STNM", stnm);
        }

        queryWrapper.orderByDesc("ID");

        return selectPage(page, queryWrapper);

    }
}
