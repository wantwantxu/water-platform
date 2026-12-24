package com.bixww.video.platform.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.video.platform.model.SsVideoPlatform;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface SsVideoPlatformMapper extends BaseMapper<SsVideoPlatform> {

    default List<SsVideoPlatform> listLatestFirst() {
        return selectList(new LambdaQueryWrapper<SsVideoPlatform>()
                .orderByDesc(SsVideoPlatform::getCreateTime));
    }
}
