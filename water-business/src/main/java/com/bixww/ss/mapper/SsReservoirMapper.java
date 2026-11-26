package com.bixww.ss.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.ss.model.SsReservoir;

import java.util.ArrayList;

public interface SsReservoirMapper extends BaseMapper<SsReservoir> {

    default int deleteMultiple(ArrayList<String> stcdList){
        if (stcdList != null && !stcdList.isEmpty()){
            return deleteBatchIds(stcdList);
        } else {
            return 1;
        }
    }

}
