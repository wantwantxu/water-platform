package com.bixww.ss.service;

import com.bixww.ss.dto.SsMessageCallDto;
import com.bixww.ss.query.SsQuery;

import java.util.ArrayList;
import java.util.List;

public interface SsMessageCallService {

    List<SsMessageCallDto> list(SsQuery query);

    int deleteMultiple(ArrayList<String> idList);

    int deleteByID(SsQuery query);

    int update(SsMessageCallDto ssMessageCallDto);

    int insert(SsMessageCallDto ssMessageCallDto);


}
