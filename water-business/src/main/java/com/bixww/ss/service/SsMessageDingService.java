package com.bixww.ss.service;

import com.bixww.ss.dto.SsMessageDingDto;
import com.bixww.ss.query.SsQuery;

import java.util.ArrayList;
import java.util.List;

public interface SsMessageDingService {

    List<SsMessageDingDto> list(SsQuery query);

    int deleteMultiple(ArrayList<String> idList);

    int deleteByID(SsQuery query);

    int update(SsMessageDingDto ssMessageDingDto);

    int insert(SsMessageDingDto ssMessageDingDto);
}
