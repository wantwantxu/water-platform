package com.bixww.ss.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.ss.model.SsMessageConfig;
import com.bixww.ss.query.SsQuery;

import java.util.ArrayList;
import java.util.List;

public interface SsMessageConfigMapper extends BaseMapper<SsMessageConfig> {

    default List<SsMessageConfig> list(SsQuery query) {
        return selectList(new QueryWrapper<SsMessageConfig>());
    }

    default int deleteMultiple(ArrayList<String> idList){
        if (idList != null && idList.size() >0){
            return deleteBatchIds(idList);
        } else {
            return 1;
        }
    }
}
