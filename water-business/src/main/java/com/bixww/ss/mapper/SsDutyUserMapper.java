package com.bixww.ss.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.ss.model.SsDutyUser;
import com.bixww.ss.query.SsDutyQuery;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;
import com.bixww.xcommon.util.StringUtils;
import java.util.List;

public interface SsDutyUserMapper extends BaseMapper<SsDutyUser> {

    default List<SsDutyUser> list(SsDutyQuery query){
        String type = query.getType();
        String fullName=query.getFullName();
        QueryWrapperX queryWrapperX = new QueryWrapperX<SsDutyUser>();
        if (StringUtils.isNotBlank(type)) {
            queryWrapperX.like("TYPE", type);
        }
        if (StringUtils.isNotBlank(fullName)) {
            queryWrapperX.like("FULL_NAME", fullName);
        }

        return selectList(queryWrapperX);
    }
}
