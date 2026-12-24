package com.bixww.forecast.api.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.forecast.api.model.SsFcstPeakLagTime;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;


/**
 * 洪峰滞时表;(ss_fcst_peak_lag_time)表数据库访问层
 * @date : 2025-9-1
 */
@Mapper
public interface SsFcstPeakLagTimeMapper extends BaseMapper<SsFcstPeakLagTime> {

    default int insertBatch(String objectsId, List<SsFcstPeakLagTime> list) {
        int count = 0;
        for (SsFcstPeakLagTime item : list) {
            item.setObjectsId(objectsId);
            count += insert(item);
        }
        return count;
    }
}