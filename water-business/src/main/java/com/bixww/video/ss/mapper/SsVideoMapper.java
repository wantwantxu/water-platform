package com.bixww.video.ss.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.video.ss.model.SsVideo;
import org.apache.ibatis.annotations.Update;

public interface SsVideoMapper extends BaseMapper<SsVideo> {

    @Update("truncate table SS_VIDEO")
    void deleteSsVideo();
}
