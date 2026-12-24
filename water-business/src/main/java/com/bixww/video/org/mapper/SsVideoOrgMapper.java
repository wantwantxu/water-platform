package com.bixww.video.org.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.video.org.model.SsVideoOrg;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface SsVideoOrgMapper extends BaseMapper<SsVideoOrg> {

    default List<SsVideoOrg> listOrdered() {
        return selectList(new LambdaQueryWrapper<SsVideoOrg>()
                .orderByAsc(SsVideoOrg::getSort)
                .orderByAsc(SsVideoOrg::getId));
    }

    default List<SsVideoOrg> listAll() {
        return selectList(new LambdaQueryWrapper<SsVideoOrg>());
    }

    default List<SsVideoOrg> listRootOrgs() {
        return selectList(new LambdaQueryWrapper<SsVideoOrg>()
                .isNull(SsVideoOrg::getParentId)
                .eq(SsVideoOrg::getNodeType, "org"));
    }

    default Long countByChannelNoAndPlatform(String channelNo, String platformType) {
        return selectCount(new LambdaQueryWrapper<SsVideoOrg>()
                .eq(SsVideoOrg::getChannelNo, channelNo)
                .eq(SsVideoOrg::getPlatformType, platformType));
    }

    @Insert("INSERT INTO ss_video_org (id, parent_id, name, node_type, status, sort, create_time)"
            + " VALUES ('v_org_root', NULL, '全部站点', 'org', 1, 0, CURRENT_TIMESTAMP)"
            + " ON CONFLICT (id) DO NOTHING")
    int insertRootIfAbsent();
}
