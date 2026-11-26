package com.bixww.ss.mapper;

import com.alibaba.druid.util.StringUtils;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bixww.ss.model.SsDangerAreaInfo;
import com.bixww.ss.model.SsDangerareaWarn;
import com.bixww.ss.query.StQuery;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;

import java.util.ArrayList;
import java.util.List;

public interface SsDangerareaWarnMapper extends BaseMapper<SsDangerareaWarn> {

    default List<SsDangerareaWarn> list(StQuery queryParam){

        QueryWrapperX<SsDangerareaWarn> qw = new QueryWrapperX<>();
        // if(!StringUtils.isEmpty(queryParam.getName())){
        //     qw.like("name",queryParam.getName());
        // }
        return selectList(qw);
    }
    //
    // default IPage<SsDangerAreaInfo> getPage( StQuery query){
    //     QueryWrapper<SsDangerAreaInfo> queryWrapper = new QueryWrapper<>();
    //     if(!StringUtils.isEmpty(query.getName())){
    //         queryWrapper.like("name",query.getName());
    //     }
    //     queryWrapper.orderByAsc("id");
    //     IPage<SsDangerAreaInfo> page = new Page<>(query.getPageNo(),query.getPageSize());
    //     IPage<SsDangerAreaInfo> pages = this.selectPage(page,queryWrapper);
    //     return pages;
    // }
    //
    //批量删除
    default int deleteMultiple(ArrayList<String> shIdList){
        if (shIdList != null && shIdList.size() > 0) {
            return deleteBatchIds(shIdList);
        } else {
            return 1;
        }
    }
}
