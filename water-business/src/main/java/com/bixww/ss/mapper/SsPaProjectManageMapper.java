package com.bixww.ss.mapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.ss.model.SsPaProjectManage;
import com.bixww.ss.query.SsPaQuery;
import com.bixww.xcommon.util.StringUtils;
import com.bixww.xcommon.vo.Page;
import java.util.List;

public interface SsPaProjectManageMapper extends BaseMapper<SsPaProjectManage> {

    default List<SsPaProjectManage> list(SsPaQuery query){
        //方案id
        String projectId=query.getProjectId();
        //方案名称
        String projectNmae= query.getProjectNmae();
        //流域Id
        String bsnmId= query.getBsnmId();

        QueryWrapper queryWrapper = new QueryWrapper<SsPaProjectManage>();
        if (StringUtils.isNotBlank(projectId)) {
            queryWrapper.eq("ID",Integer.parseInt(projectId));
        }
        if (StringUtils.isNotBlank(projectNmae)) {
            queryWrapper.eq("PROJECT_NAME", projectNmae);
        }

        if (StringUtils.isNotBlank(bsnmId)) {
            queryWrapper.eq("BSNM_ID",bsnmId);
        }

        queryWrapper.orderByAsc("ID");
        return selectList(queryWrapper);
    }

    default Page<SsPaProjectManage> list(Page<SsPaProjectManage> page, SsPaQuery query){
        //方案id
        String projectId=query.getProjectId();
        //方案名称
        String projectNmae= query.getProjectNmae();
        //流域Id
        String bsnmId= query.getBsnmId();

        QueryWrapper queryWrapper = new QueryWrapper<SsPaProjectManage>();
        if (StringUtils.isNotBlank(projectId)) {
            queryWrapper.eq("ID",Integer.parseInt(projectId));
        }
        if (StringUtils.isNotBlank(projectNmae)) {
            queryWrapper.eq("PROJECT_NAME", projectNmae);
        }

        if (StringUtils.isNotBlank(bsnmId)) {
            queryWrapper.eq("BSNM_ID",bsnmId);
        }

        queryWrapper.orderByAsc("ID");

        return selectPage(page, queryWrapper);

    }
}
