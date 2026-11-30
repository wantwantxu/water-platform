package com.bixww.auth.sys.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.auth.sys.model.SysDept;
import com.bixww.auth.sys.query.SysDeptQuery;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;
import com.bixww.xcommon.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

public interface SysDeptMapper extends BaseMapper<SysDept> {

    default List<SysDept> list(SysDeptQuery query) {
        return selectList(new QueryWrapperX<SysDept>().eqIfPresent("id",query.getId()).eqIfPresent("pid",query.getPid()).like(StringUtils.isNotBlank(query.getName()),"name", '%'+query.getName()+'%'));
    }

    //删除多项
    default int deleteMultiple(ArrayList<String> deptList){
        if (deptList != null && deptList.size() > 0) {
            return deleteBatchIds(deptList);
        } else {
            return 1;
        }
    }
}