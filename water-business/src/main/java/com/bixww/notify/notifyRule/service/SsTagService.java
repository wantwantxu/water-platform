package com.bixww.notify.notifyRule.service;

import com.bixww.notify.notifyRule.model.SsTag;

import java.util.List;

public interface SsTagService {
    SsTag get(Integer id);
    List<SsTag> list();
    int save(SsTag tag);
    int update(SsTag tag);
    int delete(Integer id);
}
