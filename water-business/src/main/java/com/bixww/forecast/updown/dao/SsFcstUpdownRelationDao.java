package com.bixww.forecast.updown.dao;

import com.bixww.forecast.updown.model.SsFcstUpdownRelation;

import java.util.List;

public interface SsFcstUpdownRelationDao {

    /**
     * 查询某下游测站的所有上游关系（每个上游取最新一条配置）
     */
    List<SsFcstUpdownRelation> listLatestByDownStcd(String downStcd);
}
