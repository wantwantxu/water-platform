package com.bixww.ss.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.ss.model.SsMessageAudio;

import java.util.ArrayList;
import java.util.List;

public interface SsMessageAudioMapper extends BaseMapper<SsMessageAudio> {

    default List<SsMessageAudio> list() {
        return selectList(new QueryWrapper<SsMessageAudio>());
    }

    default int deleteMultiple(ArrayList<String> idList){
        if (idList != null && idList.size() >0){
            return deleteBatchIds(idList);
        } else {
            return 1;
        }
    }
}
