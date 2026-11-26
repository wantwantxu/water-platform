package com.bixww.video.ss.service.impl;

import com.bixww.video.ss.dao.SsVideoHierarchyDao;
import com.bixww.video.ss.dto.VideoTreeNodeDTO;
import com.bixww.video.ss.mapper.SsVideoHierarchyMapper;
import com.bixww.video.ss.model.SsVideoHierarchy;
import com.bixww.video.ss.service.SsVideoHierarchyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 视频组织结构关系表;(ss_video_hierarchy)表服务接口实现类
 * @date : 2025-8-1
 */
@Service
public class SsVideoHierarchyServiceImpl implements SsVideoHierarchyService {
    @Autowired
    private SsVideoHierarchyMapper mapper;
    @Autowired
    private SsVideoHierarchyDao dao;
    
    /** 
     * 通过ID查询单条数据 
     *
     * @param indexCode 主键
     * @return 实例对象
     */
    public SsVideoHierarchy getById(Long indexCode){
        return mapper.selectById(indexCode);
    }

    /**
     * 构建完整树
     */
    /**
     * 构建完整树
     */
    public List<VideoTreeNodeDTO> listTree() {
        List<VideoTreeNodeDTO> allNodes = dao.listHierarchyWithVideo();
        if (allNodes.isEmpty()) {
            return Collections.emptyList();
        }

        // 构造 id -> node 映射
        Map<Long, VideoTreeNodeDTO> nodeMap = allNodes.stream()
                .collect(Collectors.toMap(VideoTreeNodeDTO::getId, node -> node));

        // 保存根节点
        List<VideoTreeNodeDTO> roots = new ArrayList<>();

        for (VideoTreeNodeDTO node : allNodes) {
            if (node.getParentId() == null || node.getParentId() == 0) {
                // 根节点
                roots.add(node);
            } else {
                VideoTreeNodeDTO parent = nodeMap.get(node.getParentId());
                if (parent != null) {
                    parent.getChildren().add(node);
                } else {
                    // 如果数据异常（找不到父节点），当作根节点
                    roots.add(node);
                }
            }
        }

        return roots;
    }

    /**
     * 查某个节点及其子树
     */
    public VideoTreeNodeDTO getSubTree(Long nodeId) {
        List<VideoTreeNodeDTO> tree = listTree();
        return findNode(tree, nodeId);
    }

    private VideoTreeNodeDTO findNode(List<VideoTreeNodeDTO> nodes, Long id) {
        for (VideoTreeNodeDTO node : nodes) {
            if (node.getId().equals(id)) {
                return node;
            }
            VideoTreeNodeDTO found = findNode(node.getChildren(), id);
            if (found != null) {
                return found;
            }
        }
        return null;
    }

    private VideoTreeNodeDTO toDTO(SsVideoHierarchy entity) {
        VideoTreeNodeDTO dto = new VideoTreeNodeDTO();
        dto.setId(entity.getId());
        dto.setParentId(entity.getParentId());
        dto.setNodeType(entity.getNodeType());
        dto.setCode(entity.getCode());
        dto.setName(entity.getName());
        dto.setDepth(entity.getDepth());
        dto.setPath(entity.getPath());
        dto.setLeaf(entity.getLeaf());
        return dto;
    }

    /**
     * 新增数据
     *
     * @param ssVideoHierarchy 实例对象
     * @return 实例对象
     */
    public SsVideoHierarchy insert(SsVideoHierarchy ssVideoHierarchy){
        mapper.insert(ssVideoHierarchy);
        return ssVideoHierarchy;
    }
    
    /** 
     * 更新数据
     *
     * @param ssVideoHierarchy 实例对象
     * @return 实例对象
     */
    public SsVideoHierarchy update(SsVideoHierarchy ssVideoHierarchy){
        mapper.updateById(ssVideoHierarchy);
        return getById(ssVideoHierarchy.getId());
    }
    
    /** 
     * 通过主键删除数据
     *
     * @param indexCode 主键
     * @return 是否成功
     */
    public boolean deleteById(String indexCode){
        int total = mapper.deleteById(indexCode);
        return total > 0;
    }
}