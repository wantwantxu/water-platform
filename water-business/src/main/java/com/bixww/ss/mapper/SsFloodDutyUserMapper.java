package com.bixww.ss.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.ss.model.SsFloodDutyUser;
import com.bixww.ss.query.SsFloodDutyUserQuery;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;
import com.bixww.xcommon.util.StringUtils;
import java.util.List;

public interface SsFloodDutyUserMapper extends BaseMapper<SsFloodDutyUser> {

    default List<SsFloodDutyUser> list(SsFloodDutyUserQuery query){
        String tel = query.getTel();
        String fullName=query.getFullName();
        QueryWrapperX queryWrapperX = new QueryWrapperX<SsFloodDutyUser>();
        if (StringUtils.isNotBlank(tel)) {
            queryWrapperX.like("TEL", tel);
        }
        if (StringUtils.isNotBlank(fullName)) {
            queryWrapperX.like("FULL_NAME", fullName);
        }

       // queryWrapperX.orderByDesc("CREATE_DATE");

        return selectList(queryWrapperX);
    }





}
