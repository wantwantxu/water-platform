package com.bixww.auth.sys.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.auth.sys.model.SysMenu;
import com.bixww.auth.sys.query.SysMenuQuery;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;

import java.util.ArrayList;
import java.util.List;

public interface SysMenuMapper extends BaseMapper<SysMenu> {

    default List<SysMenu> list(SysMenuQuery query) {
        return selectList(new QueryWrapperX<SysMenu>().
                eqIfPresent("id", query.getId()).
                eqIfPresent("pid", query.getPid()).
                eqIfPresent("sys_id", query.getSysId()).
                eqIfPresent("is_show", query.getIsShow()).
                orderByAsc("sort"));
    }

    //删除多项
    default int deleteMultiple(ArrayList<String> menuList){
        if (menuList != null && menuList.size() > 0) {
            return deleteBatchIds(menuList);
        } else {
            return 1;
        }
    }
}
