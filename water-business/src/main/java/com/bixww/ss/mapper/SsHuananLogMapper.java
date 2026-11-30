package com.bixww.ss.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.ss.model.SsHuananLog;
import com.bixww.ss.query.SsHuananLogQuery;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import java.util.List;

public interface SsHuananLogMapper extends BaseMapper<SsHuananLog> {

    default List<SsHuananLog> list(SsHuananLogQuery query){
        QueryWrapper<SsHuananLog> queryWrapperX = new QueryWrapper<>();
        if (query.getId() != null) {
            queryWrapperX.like("ID", query.getId());
        }

        queryWrapperX.orderByDesc("CREATE_TIME");
        return selectList(queryWrapperX);
    }
}
