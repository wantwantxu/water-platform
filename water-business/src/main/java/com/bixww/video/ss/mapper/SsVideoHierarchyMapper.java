package com.bixww.video.ss.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.bixww.video.ss.model.SsVideoHierarchy;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;


/**
 * 视频组织结构关系表;(ss_video_hierarchy)表数据库访问层
 * @date : 2025-8-1
 */
@Mapper
public interface SsVideoHierarchyMapper extends BaseMapper<SsVideoHierarchy>{
    /** 
     * 分页查询指定行数据
     *
     * @param page 分页参数
     * @param wrapper 动态查询条件
     * @return 分页对象列表
     */
    IPage<SsVideoHierarchy> selectByPage(IPage<SsVideoHierarchy> page , @Param(Constants.WRAPPER) Wrapper<SsVideoHierarchy> wrapper);

    @Delete("delete from ss_video_hierarchy")
    void deleteAll();
}