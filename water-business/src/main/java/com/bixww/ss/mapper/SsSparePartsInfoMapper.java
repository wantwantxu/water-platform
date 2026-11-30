package com.bixww.ss.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.ss.model.SsSparePartsInfo;
import com.bixww.ss.query.SsBpbjQuery;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;
import java.util.ArrayList;
import java.util.List;


public interface SsSparePartsInfoMapper extends BaseMapper<SsSparePartsInfo> {

    default List<SsSparePartsInfo> list(SsBpbjQuery queryParam){
        return selectList(new QueryWrapperX<SsSparePartsInfo>().eqIfPresent("name",queryParam.getName()));
    }

    /**
     *删除多项
     */
    default int deleteMultiple(ArrayList<String> ruleList){
        if (ruleList != null && ruleList.size() > 0) {
            return deleteBatchIds(ruleList);
        } else {
            return 1;
        }
    }
}
