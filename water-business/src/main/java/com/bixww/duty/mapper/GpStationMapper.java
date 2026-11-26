package com.bixww.duty.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.duty.model.GpStation;
import com.bixww.xcommon.util.StringUtils;

import java.util.List;

public interface GpStationMapper extends BaseMapper<GpStation> {

    /**
     * 关键字搜索
     * @param keyword 搜索关键字
     * @return 站点列表
     */
    @DS("gp")
    default List<GpStation> searchByKeyword(String keyword) {
        return selectList(new QueryWrapper<GpStation>()
                .eq("f_deletemark", 0) // 未删除
                .eq("f_enabledmark", 1) // 已启用
                .and(StringUtils.isNotBlank(keyword), wrapper ->
                        wrapper.like("gp_name", keyword)
                )
                .orderByDesc("gp_sort") // 按排序字段降序
        );
    }

}
