package com.bixww.ss.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.ss.model.SsHexinzhouislandInfo;
import com.bixww.ss.query.SsQuery;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;
import com.bixww.xcommon.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

public interface SsHexinzhouislandInfoMapper extends BaseMapper<SsHexinzhouislandInfo> {

    default List<SsHexinzhouislandInfo> list(SsQuery queryParam){

        String name = queryParam.getName();
        QueryWrapperX queryWrapperX = new QueryWrapperX<SsHexinzhouislandInfo>();
        if (StringUtils.isNotBlank(name)) {
            queryWrapperX.like("name", name);
        }
        return selectList(queryWrapperX);
    }

    //批量删除
    default int deleteMultiple(ArrayList<String> ssidList){
        if (ssidList != null && ssidList.size() >0){
            return deleteBatchIds(ssidList);
        } else {
            return 1;
        }
    }

}
