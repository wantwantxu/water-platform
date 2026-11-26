package com.bixww.forecast.pa.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.forecast.pa.model.SsPaPlanParams;
import com.bixww.forecast.pa.query.SsPaPlanParamsQuery;
import com.bixww.xcommon.util.StringUtils;
import com.bixww.xcommon.vo.Page;
import java.util.List;

public interface SsPaPlanParamsMapper extends BaseMapper<SsPaPlanParams> {

    /**
     * 构建查询条件（复用逻辑）
     */
    default QueryWrapper<SsPaPlanParams> buildQueryWrapper(SsPaPlanParamsQuery query) {
        QueryWrapper<SsPaPlanParams> wrapper = new QueryWrapper<>();

        if (query.getId() != null) {
            wrapper.eq("id", query.getId());
        }
        if (StringUtils.isNotBlank(query.getStcd())) {
            wrapper.eq("stcd", query.getStcd());
        }
        if (StringUtils.isNotBlank(query.getPlanId())) {
            wrapper.eq("plan_id", query.getPlanId());
        }
        if (StringUtils.isNotBlank(query.getBasinId())) {
            wrapper.eq("basin_id", query.getBasinId());
        }

        wrapper.orderByDesc("id");
        return wrapper;
    }

    /**
     * 查询不分页
     */
    default List<SsPaPlanParams> list(SsPaPlanParamsQuery query) {
        return selectList(buildQueryWrapper(query));
    }

    /**
     * 查询分页
     */
    default Page<SsPaPlanParams> list(Page<SsPaPlanParams> page, SsPaPlanParamsQuery query) {
        return selectPage(page, buildQueryWrapper(query));
    }
}
