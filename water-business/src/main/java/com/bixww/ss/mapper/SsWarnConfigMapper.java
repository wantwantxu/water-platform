package com.bixww.ss.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.ss.dto.SsWarnConfigDto;
import com.bixww.ss.model.SsWarnConfig;
import com.bixww.ss.query.SsMessageQuery;
import com.bixww.xcommon.util.StringUtils;

import java.util.List;

public interface SsWarnConfigMapper extends BaseMapper<SsWarnConfig> {

    default List<SsWarnConfig> list(SsMessageQuery query){
        String msgType = query.getMsgType();
        return selectList(new QueryWrapper<SsWarnConfig>().eq(StringUtils.isNotBlank(msgType),"msg_type",msgType));
    }

    default Long count(SsWarnConfigDto ssWarnConfigDto){
        return selectCount(new QueryWrapper<SsWarnConfig>().eq("msg_type",ssWarnConfigDto.getMsgType())
                .eq("warn_scope",ssWarnConfigDto.getWarnScope())
                .eq("operator_type",ssWarnConfigDto.getOperatorType())
                .eq("warn_value",ssWarnConfigDto.getWarnValue()));
    }

    default int deleteMultiple(List<Integer> idList){
        if (idList != null && !idList.isEmpty()) {
            return deleteBatchIds(idList);
        } else {
            return 1;
        }
    }
}
