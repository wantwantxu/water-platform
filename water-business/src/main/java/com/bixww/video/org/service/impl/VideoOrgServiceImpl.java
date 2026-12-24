package com.bixww.video.org.service.impl;

import com.bixww.auth.core.context.DataScopeContext;
import com.bixww.video.org.mapper.SsVideoOrgMapper;
import com.bixww.video.org.model.SsVideoOrg;
import com.bixww.video.org.service.VideoOrgService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class VideoOrgServiceImpl implements VideoOrgService {

    @Resource
    private SsVideoOrgMapper orgMapper;

    @Override
    public List<SsVideoOrg> tree() {
        List<SsVideoOrg> all = orgMapper.listOrdered();
        if (!DataScopeContext.isSuperAdmin()) {
            Set<String> allowedStcds = DataScopeContext.getAllowedStcds();
            if (allowedStcds == null || allowedStcds.isEmpty()) {
                return Collections.emptyList();
            }
            Map<String, SsVideoOrg> nodesById = all.stream()
                    .collect(Collectors.toMap(SsVideoOrg::getId, node -> node, (left, right) -> left, LinkedHashMap::new));
            Set<String> visibleIds = new HashSet<>();
            for (SsVideoOrg node : all) {
                if ("device".equals(node.getNodeType()) && allowedStcds.contains(node.getStcd())) {
                    SsVideoOrg current = node;
                    Set<String> visited = new HashSet<>();
                    while (current != null && current.getId() != null && visited.add(current.getId())) {
                        visibleIds.add(current.getId());
                        current = nodesById.get(current.getParentId());
                    }
                }
            }
            all = all.stream().filter(node -> visibleIds.contains(node.getId())).collect(Collectors.toList());
        }
        // 每个机构节点挂直接设备数
        Map<String, Long> countByParent = all.stream()
                .filter(n -> "device".equals(n.getNodeType()))
                .collect(Collectors.groupingBy(n -> n.getParentId() == null ? "" : n.getParentId(), Collectors.counting()));
        all.forEach(n -> n.setDeviceCount(countByParent.getOrDefault(n.getId(), 0L)));

        Map<String, List<SsVideoOrg>> byParent = all.stream()
                .collect(Collectors.groupingBy(n -> n.getParentId() == null ? "" : n.getParentId()));
        List<SsVideoOrg> roots = byParent.getOrDefault("", Collections.emptyList());
        Set<String> visited = new HashSet<>();
        roots.forEach(r -> attachChildren(r, byParent, visited));
        return roots;
    }

    private void attachChildren(SsVideoOrg node, Map<String, List<SsVideoOrg>> byParent, Set<String> visited) {
        if (node.getId() == null || !visited.add(node.getId())) {
            node.setChildren(Collections.emptyList());
            return;
        }
        List<SsVideoOrg> children = byParent.getOrDefault(node.getId(), Collections.emptyList());
        node.setChildren(children);
        children.forEach(c -> attachChildren(c, byParent, visited));
    }

    @Override
    public int save(SsVideoOrg node) {
        if (node.getId() == null || node.getId().isEmpty()) {
            node.setId("vo_" + UUID.randomUUID().toString().replace("-", ""));
            if (node.getCreateTime() == null) {
                node.setCreateTime(new Date());
            }
            return orgMapper.insert(node);
        }
        return orgMapper.updateById(node);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int delete(SsVideoOrg node) {
        List<SsVideoOrg> all = orgMapper.listAll();
        Map<String, List<SsVideoOrg>> childrenByParent = all.stream()
                .collect(Collectors.groupingBy(child -> child.getParentId() == null ? "" : child.getParentId()));
        Map<String, SsVideoOrg> nodesById = all.stream()
                .collect(Collectors.toMap(SsVideoOrg::getId, item -> item, (left, right) -> left, LinkedHashMap::new));
        List<String> ids = new ArrayList<>();
        List<SsVideoOrg> subtree = new ArrayList<>();
        collectSubTree(node.getId(), nodesById, childrenByParent, subtree, new HashSet<>());
        subtree.forEach(item -> ids.add(item.getId()));
        if (!DataScopeContext.isSuperAdmin()) {
            Set<String> allowedStcds = DataScopeContext.getAllowedStcds();
            for (SsVideoOrg item : subtree) {
                if ("device".equals(item.getNodeType())
                        && (allowedStcds == null || !allowedStcds.contains(item.getStcd()))) {
                    throw new AccessDeniedException("无权删除该站点或未分配站点的视频设备");
                }
            }
        }
        if (!ids.isEmpty()) {
            orgMapper.deleteBatchIds(ids);
        }
        return ids.size();
    }

    private void collectSubTree(String id, Map<String, SsVideoOrg> nodesById,
                                Map<String, List<SsVideoOrg>> childrenByParent,
                                List<SsVideoOrg> out, Set<String> visited) {
        if (id == null || !visited.add(id)) {
            return;
        }
        SsVideoOrg node = nodesById.get(id);
        if (node == null) {
            return;
        }
        out.add(node);
        childrenByParent.getOrDefault(id, Collections.emptyList())
                .forEach(child -> collectSubTree(child.getId(), nodesById, childrenByParent, out, visited));
    }
}
