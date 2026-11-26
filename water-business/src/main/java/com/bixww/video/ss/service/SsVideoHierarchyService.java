package com.bixww.video.ss.service;

import com.bixww.video.ss.dto.VideoTreeNodeDTO;
import com.bixww.video.ss.model.SsVideoHierarchy;

import java.util.List;

/**
 * 视频组织结构关系表;(ss_video_hierarchy)表服务接口
 * @date : 2025-8-1
 */
public interface SsVideoHierarchyService{

    /**
     * 得到视频树形结构
     * @return
     */
    List<VideoTreeNodeDTO> listTree();
    /**
     * 查某个节点及其子树
     */
    VideoTreeNodeDTO getSubTree(Long nodeId);
    
    /** 
     * 通过ID查询单条数据 
     *
     * @param indexCode 主键
     * @return 实例对象
     */
    SsVideoHierarchy getById(Long indexCode);

    /** 
     * 新增数据
     *
     * @param ssVideoHierarchy 实例对象
     * @return 实例对象
     */
    SsVideoHierarchy insert(SsVideoHierarchy ssVideoHierarchy);
    /** 
     * 更新数据
     *
     * @param ssVideoHierarchy 实例对象
     * @return 实例对象
     */
    SsVideoHierarchy update(SsVideoHierarchy ssVideoHierarchy);
    /** 
     * 通过主键删除数据
     *
     * @param indexCode 主键
     * @return 是否成功
     */
    boolean deleteById(String indexCode);
}