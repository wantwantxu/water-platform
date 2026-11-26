package com.bixww.video.ss.controller;

import com.bixww.video.ss.dto.VideoTreeNodeDTO;
import com.bixww.video.ss.model.SsVideoHierarchy;
import com.bixww.video.ss.service.SsVideoHierarchyService;
import com.bixww.xcommon.vo.CommonResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * 视频组织结构关系表;(ss_video_hierarchy)表控制层
 * @date : 2025-8-1
 */
@RestController
@RequestMapping("/ss/video/hierarchy")
public class SsVideoHierarchyController{
    @Autowired
    private SsVideoHierarchyService service;

    /**
     * 返回层级结构
     *
     * @return 实例对象
     */
    @GetMapping("/listVideoTree")
    public CommonResult<List<VideoTreeNodeDTO>> listVideoTree(){
        return CommonResult.success(service.listTree());
    }

    /**
     * 新增数据
     *
     * @param ssVideoHierarchy 实例对象
     * @return 实例对象
     */
    @PostMapping("/insert")
    public CommonResult<SsVideoHierarchy> insert(@RequestBody SsVideoHierarchy ssVideoHierarchy){
        return CommonResult.success(service.insert(ssVideoHierarchy));
    }
    
    /** 
     * 更新数据
     *
     * @param ssVideoHierarchy 实例对象
     * @return 实例对象
     */
    @PutMapping("/update")
    public CommonResult<SsVideoHierarchy> update(@RequestBody SsVideoHierarchy ssVideoHierarchy){
        return CommonResult.success(service.update(ssVideoHierarchy));
    }
    
    /** 
     * 通过主键删除数据
     *
     * @param indexCode 主键
     * @return 是否成功
     */
    @DeleteMapping("/deleteById")
    public CommonResult<Boolean> deleteById(@PathVariable("indexCode") String indexCode){
        return CommonResult.success(service.deleteById(indexCode));
    }
}