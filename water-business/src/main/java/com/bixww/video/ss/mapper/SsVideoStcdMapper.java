package com.bixww.video.ss.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.video.ss.model.SsVideoStcd;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;

import java.util.List;

public interface SsVideoStcdMapper extends BaseMapper<SsVideoStcd> {

    default List<SsVideoStcd> select(String indexCode) {

        return selectList(new QueryWrapperX<SsVideoStcd>().eq("INDEX_CODE", indexCode));
    }

}
