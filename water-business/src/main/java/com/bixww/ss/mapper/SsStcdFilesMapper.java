package com.bixww.ss.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.ss.model.SsStcdFiles;
import com.bixww.ss.query.SsStcdFilesQuery;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;

import java.util.ArrayList;
import java.util.List;

public interface SsStcdFilesMapper extends BaseMapper<SsStcdFiles> {

    default List<SsStcdFiles> list(SsStcdFilesQuery query){
        return selectList(new QueryWrapperX<SsStcdFiles>().eqIfPresent("id",query.getId()));
    }

    default int deleteMultiple(List<Integer> idList){
        if (idList != null && idList.size() > 0) {
            return deleteBatchIds(idList);
        } else {
            return 1;
        }
    }
}
