package com.bixww.auth.sys.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.auth.sys.model.SysDict;
import com.bixww.auth.sys.query.SysDictQuery;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;
import com.bixww.xcommon.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

public interface SysDictMapper extends BaseMapper<SysDict> {
    default List<SysDict> list(SysDictQuery query) {
        return selectList(new QueryWrapperX<SysDict>().eqIfPresent("id",query.getId()).like(StringUtils.isNotBlank(query.getDictType()),"dict_type", '%'+query.getDictType()+'%').orderByDesc("dict_type"));
    }

    //删除多项
    default int deleteMultiple(ArrayList<String> dictList){
        if (dictList != null && dictList.size() > 0) {
            return deleteBatchIds(dictList);
        } else {
            return 1;
        }
    }


}
