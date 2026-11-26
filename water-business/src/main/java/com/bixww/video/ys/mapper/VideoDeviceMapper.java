package com.bixww.video.ys.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.video.ys.model.VideoDevice;
import com.bixww.video.ys.query.VideoQuery;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;
import com.bixww.xcommon.util.StringUtils;

import java.util.List;

public interface VideoDeviceMapper extends BaseMapper<VideoDevice> {

    default List<VideoDevice> list(VideoQuery query) {
        String comments = query.getComments();
        String officeName = query.getOfficeName();
        String accessType = query.getAccessType();
        String videName = query.getVideoName();
        String addvcd = query.getAddvcd();
        String rvnm= query.getRvnm();
        QueryWrapperX queryWrapperX = new QueryWrapperX<VideoDevice>();
        if (StringUtils.isNotBlank(videName)) {
            queryWrapperX.likeIfPresent("video_name", videName);
        }
        if (StringUtils.isNotBlank(comments)) {
            queryWrapperX.eqIfPresent("comments", comments);
        }
        if (StringUtils.isNotBlank(officeName)) {
            queryWrapperX.eqIfPresent("office_name", officeName);
        }
        if (StringUtils.isNotBlank(accessType)) {
            queryWrapperX.eqIfPresent("access_type", accessType);
        }
        if (StringUtils.isNotBlank(addvcd)) {
            queryWrapperX.eqIfPresent("addvcd", addvcd);
        }
        if (StringUtils.isNotBlank(rvnm)) {
            queryWrapperX.eqIfPresent("rvnm",rvnm);
        }
        return selectList(queryWrapperX);
    }
}
