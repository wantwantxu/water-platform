package com.bixww.forecast.api.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.forecast.api.model.SsFcstPR;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 降雨径流关系表;(ss_fcst_p_r)表数据库访问层
 * @date : 2025-9-1
 */
@Mapper
public interface SsFcstPRMapper extends BaseMapper<SsFcstPR> {

    default int insertBatch(List<SsFcstPR> list) {
        int count = 0;
        for (SsFcstPR item : list) {
            count += insert(item);
        }
        return count;
    }
}