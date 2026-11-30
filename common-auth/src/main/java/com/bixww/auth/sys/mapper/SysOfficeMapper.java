package com.bixww.auth.sys.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.auth.sys.dto.SysOfficeDto;
import com.bixww.auth.sys.model.SysOffice;
import com.bixww.auth.sys.query.SysOfficeQuery;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;
import com.bixww.xcommon.util.StringUtils;
import org.apache.ibatis.annotations.Select;

import java.util.ArrayList;
import java.util.List;

public interface SysOfficeMapper extends BaseMapper<SysOffice> {
    default List<SysOffice> list(SysOfficeQuery query) {
        return selectList(new QueryWrapperX<SysOffice>().eqIfPresent("id",query.getId()).like(StringUtils.isNotBlank(query.getName()),"name", '%'+query.getName()+'%'));
    }

    //删除多项
    default int deleteMultiple(ArrayList<String> officeList){
        if (officeList != null && officeList.size() > 0) {
            return deleteBatchIds(officeList);
        } else {
            return 1;
        }
    }

    @Select("select * from ss_sys_office")
    List<SysOfficeDto> selectAll();
}
