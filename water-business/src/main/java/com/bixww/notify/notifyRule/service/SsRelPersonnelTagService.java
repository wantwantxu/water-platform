package com.bixww.notify.notifyRule.service;


import com.bixww.notify.notifyRule.dto.RelPersonnelAndTagDTO;
import com.bixww.notify.notifyRule.dto.TagWithPersonnelDTO;
import com.bixww.notify.notifyRule.query.PersonnelTagQuery;

import java.util.List;

public interface SsRelPersonnelTagService {
    List<RelPersonnelAndTagDTO> list(PersonnelTagQuery query);

    /** 按标签分组查询人员树（一级标签，二级人员） */
    List<TagWithPersonnelDTO> treeList();

    int save(RelPersonnelAndTagDTO relStaffAndTag);
    int update(RelPersonnelAndTagDTO relStaffAndTag);
    int delete(Integer id);
}
