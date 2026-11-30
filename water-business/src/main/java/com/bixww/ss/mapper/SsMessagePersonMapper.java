package com.bixww.ss.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.ss.model.SsMessagePerson;
import com.bixww.ss.query.SsQuery;
import com.bixww.xcommon.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

public interface SsMessagePersonMapper extends BaseMapper<SsMessagePerson> {

    default List<SsMessagePerson> list(SsQuery query) {
        String name = query.getName();
        return selectList(new QueryWrapper<SsMessagePerson>().like(StringUtils.isNotBlank(name),"name",name));
    }

    default int deleteMultiple(ArrayList<String> idList){
        if (idList != null && idList.size() >0){
            return deleteBatchIds(idList);
        } else {
            return 1;
        }
    }

}
