package com.bixww.video.ss.model;

import com.baomidou.mybatisplus.annotation.TableId;

import java.io.Serializable;

/**
 * 视频组织结构关系表;null数据表的PO对象
 * @date : 2025-8-1
 */
public class SsVideoHierarchy implements Serializable,Cloneable{

    @TableId
    private Long id;

    private Long parentId;

    private String nodeType;

    private String code;

    private String name;

    private Integer depth;

    private String path;

    private Boolean isLeaf;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    public String getNodeType() {
        return nodeType;
    }

    public void setNodeType(String nodeType) {
        this.nodeType = nodeType;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getDepth() {
        return depth;
    }

    public void setDepth(Integer depth) {
        this.depth = depth;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public Boolean getLeaf() {
        return isLeaf;
    }

    public void setLeaf(Boolean leaf) {
        isLeaf = leaf;
    }
}