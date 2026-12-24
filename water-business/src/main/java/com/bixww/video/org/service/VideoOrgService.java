package com.bixww.video.org.service;

import com.bixww.video.org.model.SsVideoOrg;

import java.util.List;

public interface VideoOrgService {

    List<SsVideoOrg> tree();

    int save(SsVideoOrg node);

    int delete(SsVideoOrg node);
}
