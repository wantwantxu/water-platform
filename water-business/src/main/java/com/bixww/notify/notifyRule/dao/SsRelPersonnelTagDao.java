package com.bixww.notify.notifyRule.dao;


import com.bixww.notify.notifyRule.dto.RelPersonnelAndTagDTO;
import com.bixww.notify.notifyRule.query.PersonnelTagQuery;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

public interface SsRelPersonnelTagDao {

    List<RelPersonnelAndTagDTO> list(@Param("query") PersonnelTagQuery query);

    /** 按标签分组查询人员（扁平行），Service 层聚合成树 */
    List<Map<String, Object>> listGroupByTag();
}
