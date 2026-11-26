package com.bixww.threshold.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.threshold.model.SsConfigExternalTransfer;
import com.bixww.duty.query.ExternalTransferConfigQuery;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;
import org.apache.ibatis.annotations.Mapper;

import java.util.Date;
import java.util.List;

@Mapper
public interface SsConfigExternalTransferMapper extends BaseMapper<SsConfigExternalTransfer> {

    default List<SsConfigExternalTransfer> list(ExternalTransferConfigQuery query) {
        Integer enable = query.getEnable();
        Integer sendFrequency = query.getSendFrequency();
        Date startTime = query.getStartTime();
        Date endTime = query.getEndTime();

        QueryWrapperX queryWrapperX = new QueryWrapperX<SsConfigExternalTransfer>()
                .eqIfPresent("enable", enable)
                .eqIfPresent("send_frequency", sendFrequency);
        if(null != startTime){
            queryWrapperX.ge("start_time", startTime);
        }
        if(null != endTime){
            queryWrapperX.ge("end_time", endTime);
        }
        // 使用 SsExternalTransferConfig 作为 QueryWrapper 的类型参数
        return selectList(queryWrapperX);    // 修正字段名
    }


}
