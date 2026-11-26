package com.bixww.video.ss.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.video.ss.dto.VideoTreeNodeDTO;
import com.bixww.video.ss.model.SsVideoHierarchy;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 视频组织结构关系表;(ss_video_hierarchy)表数据库访问层
 * @date : 2025-8-1
 */
@Mapper
public interface SsVideoHierarchyDao extends BaseMapper<SsVideoHierarchy>{
     /**
      * 返回树形结构
      * @return
      */
    List<VideoTreeNodeDTO> listHierarchyWithVideo();
}