package com.bixww.ss.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.ss.model.SsMessageCall;
import com.bixww.ss.query.SsQuery;
import com.bixww.xcommon.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

public interface SsMessageCallMapper extends BaseMapper<SsMessageCall> {


    default List<SsMessageCall> list(SsQuery query) {
        String name = query.getName();
        return selectList(new QueryWrapper<SsMessageCall>().like(StringUtils.isNotBlank(name),"name",name));
    }

    default int deleteMultiple(ArrayList<String> idList){
        if (idList == null || idList.isEmpty()) {
            return 0;
        }
        return deleteBatchIds(idList);
    }
}
