package com.bixww.forecast.pa.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.forecast.pa.model.SsPaPlan;
import com.bixww.forecast.pa.query.SsPaPlanQuery;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;
import com.bixww.xcommon.vo.Page;

import java.util.List;

public interface SsPaPlanMapper extends BaseMapper<SsPaPlan> {

    /**
     * 构建查询条件的通用方法
     */
    default QueryWrapperX<SsPaPlan> buildQueryWrapper(SsPaPlanQuery query) {
        QueryWrapperX<SsPaPlan> queryWrapper = new QueryWrapperX<>();

        // 方案id
        if (query.getId() != null) {
            queryWrapper.eq("id", query.getId());
        }

        // 方案名称
        if (query.getPlanName() != null && !query.getPlanName().isEmpty()) {
            queryWrapper.like("plan_name", query.getPlanName());
        }

        // 流域Id
        if (query.getBasinId() != null && !query.getBasinId().isEmpty()) {
            queryWrapper.eq("basin_id", query.getBasinId());
        }

        // 其他可以根据需要继续添加更多条件

        // 默认按id升序排序
        queryWrapper.orderByAsc("id");

        return queryWrapper;
    }

    /**
     * 获取所有符合查询条件的方案
     */
    default List<SsPaPlan> list(SsPaPlanQuery query) {
        QueryWrapperX<SsPaPlan> queryWrapper = buildQueryWrapper(query);
        return selectList(queryWrapper);
    }

    /**
     * 获取符合查询条件的分页方案
     */
    default Page<SsPaPlan> list(Page<SsPaPlan> page, SsPaPlanQuery query) {
        QueryWrapperX<SsPaPlan> queryWrapper = buildQueryWrapper(query);
        return selectPage(page, queryWrapper);
    }
}
