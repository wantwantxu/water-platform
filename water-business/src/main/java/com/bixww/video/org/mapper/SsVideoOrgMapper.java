package com.bixww.video.org.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.video.org.model.SsVideoOrg;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SsVideoOrgMapper extends BaseMapper<SsVideoOrg> {

    @Insert("INSERT INTO ss_video_org (id, parent_id, name, node_type, status, sort, create_time)"
            + " VALUES ('v_org_root', NULL, '全部站点', 'org', 1, 0, CURRENT_TIMESTAMP)"
            + " ON CONFLICT (id) DO NOTHING")
    int insertRootIfAbsent();
}
