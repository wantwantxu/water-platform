package com.bixww.notify.notifyRule.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.notify.notifyRule.model.SsPersonnelInfo;
import com.bixww.notify.notifyRule.query.PersonnelInfoQuery;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;
import com.bixww.xcommon.util.StringUtils;

import java.util.List;

public interface SsPersonnelInfoMapper extends BaseMapper<SsPersonnelInfo> {

    default List<SsPersonnelInfo> list(PersonnelInfoQuery query) {
        QueryWrapperX queryWrapperX = new QueryWrapperX<SsPersonnelInfo>();
        // 行政区划代码精确匹配
        String addvcd = query.getAddvcd();
        String fullName = query.getFullName();
        String tel = query.getTel();
        String job = query.getJob();
        Integer status = query.getStatus();
        if (StringUtils.isNotBlank(addvcd)) {
            queryWrapperX.eq("addvcd", addvcd);
        }
        // 姓名模糊查询
        if (StringUtils.isNotBlank(addvcd)) {
            queryWrapperX.like("full_name", fullName);
        }
        // 电话精确匹配
        if (StringUtils.isNotBlank(addvcd)) {
            queryWrapperX.eq("tel", tel);
        }
        // 职务模糊查询
        if (StringUtils.isNotBlank(addvcd)) {
            queryWrapperX.like("job", job);
        }
        // 状态精确匹配
        if (StringUtils.isNotBlank(addvcd)) {
            queryWrapperX.eq("status", status);
        }
        return selectList(queryWrapperX);
    }

}
