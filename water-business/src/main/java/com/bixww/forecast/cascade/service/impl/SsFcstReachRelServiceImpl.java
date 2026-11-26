package com.bixww.forecast.cascade.service.impl;

import com.bixww.forecast.cascade.mapper.SsFcstReachRelMapper;
import com.bixww.forecast.cascade.model.SsFcstReachRel;
import com.bixww.forecast.cascade.service.SsFcstReachRelService;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class SsFcstReachRelServiceImpl implements SsFcstReachRelService {

    @Autowired
    private SsFcstReachRelMapper ssFcstReachRelMapper;

    @Override
    public List<SsFcstReachRel> listAll() {
        return ssFcstReachRelMapper.list();
    }

    /**
     * 查询当前节点的直接下游关系
     */
    @Override
    public List<SsFcstReachRel> listChildByUpstreamStcd(String upstreamStcd) {
        return ssFcstReachRelMapper.selectList(
                new QueryWrapperX<SsFcstReachRel>().eq("upstream_stcd", upstreamStcd)
        );
    }

    /**
     * 获取 rootStation 下游所有测站编码（递归/BFS方式）
     */
    @Override
    public List<SsFcstReachRel> listDownstreamStcd(String rootStation) {
        Set<Integer> visitedIds = new HashSet<>();
        List<SsFcstReachRel> result = new ArrayList<>();
        Queue<String> queue = new LinkedList<>();
        queue.add(rootStation);

        while (!queue.isEmpty()) {
            String current = queue.poll();
            List<SsFcstReachRel> children = this.listChildByUpstreamStcd(current);
            if (children != null && !children.isEmpty()) {
                for (SsFcstReachRel rel : children) {
                    if (!visitedIds.contains(rel.getId())) {
                        visitedIds.add(rel.getId());
                        result.add(rel);
                        String downstream = rel.getDownstreamStcd();
                        if (downstream != null) {
                            queue.add(downstream);
                        }
                    }
                }
            }
        }

        return result;
    }

    @Override
    public boolean saveOrUpdate(SsFcstReachRel rel) {
        if (rel == null) {
            return false;
        }
        if (rel.getId() > 0) {
            return ssFcstReachRelMapper.updateById(rel) > 0;
        }
        return ssFcstReachRelMapper.insert(rel) > 0;
    }

    @Override
    public boolean removeById(Integer id) {
        if (id == null) {
            return false;
        }
        return ssFcstReachRelMapper.deleteById(id) > 0;
    }
}
