package com.bixww.forecast.cascade.service;


import com.bixww.forecast.cascade.model.SsFcstReachRel;

import java.util.List;

public interface SsFcstReachRelService {

    List<SsFcstReachRel> listAll();

    List<SsFcstReachRel> listChildByUpstreamStcd(String upstreamStcd);

    List<SsFcstReachRel> listDownstreamStcd(String rootStation);

    boolean saveOrUpdate(SsFcstReachRel rel);

    boolean removeById(Integer id);
}
