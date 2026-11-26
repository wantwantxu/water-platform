package com.bixww.ss.service.impl;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.bixww.ss.mapper.SsEmergencyPlanMapper;
import com.bixww.ss.model.SsEmergencyPlan;
import com.bixww.ss.query.SsEmergencyPlanQuery;
import com.bixww.ss.service.SsEmergencyPlanService;
import com.bixww.xcommon.util.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.File;
import java.util.List;

@Service
public class SsEmergencyPlanServiceImpl implements SsEmergencyPlanService {

    @Resource
    private SsEmergencyPlanMapper mapper;

    private final String path="/home/files/";

    @Override
    public List<SsEmergencyPlan> list(SsEmergencyPlanQuery query) {
        QueryWrapper<SsEmergencyPlan> queryWrapper = new QueryWrapper<>();

        //STNM
        if(StringUtils.isNotBlank(query.getStnm())){
            queryWrapper.like("STNM",query.getStnm());
        }
        //ID
        if (query.getId() != null) {
            queryWrapper.eq("ID", query.getId());
        }
        //Area
        if(StringUtils.isNotBlank(query.getArea())){
            queryWrapper.eq("ADDVCD",query.getAddvcd());
        }
        queryWrapper.orderByDesc("ISSUE_DATE");
        return mapper.selectList(queryWrapper);
    }


    @Override
    public Integer insertEmergencyPlan(SsEmergencyPlan query) {
        return mapper.insert(query);
    }

    @Override
    public Integer updateEmergencyPlan(SsEmergencyPlan user) {
        return mapper.updateById(user);
    }

    @Override
    public Integer deletes(List<Integer> idList) {
        for(Integer Id:idList){
            SsEmergencyPlanQuery query=new SsEmergencyPlanQuery();
            query.setId(Id);
            SsEmergencyPlan ssEmergencyPlan=list(query).get(0);
            String filePath=path+ssEmergencyPlan.getEmergencyPlanUrl();
            File file=new File(filePath);
            // 路径为文件
            if (file.isFile()) {
                file.delete();
            }
        }
        return mapper.deleteBatchIds(idList);
    }

    @Override
    public int deleteById(SsEmergencyPlanQuery query) {
        SsEmergencyPlan ssEmergencyPlan=list(query).get(0);
        String filePath=path+ssEmergencyPlan.getEmergencyPlanUrl();
        File file=new File(filePath);
        // 路径为文件
        if (file.isFile()) {
            file.delete();
        }
        return mapper.deleteById(query.getId());
    }
}
