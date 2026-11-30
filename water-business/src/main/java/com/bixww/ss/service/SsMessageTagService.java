package com.bixww.ss.service;


import com.bixww.ss.dto.SsMessageTagDto;
import com.bixww.ss.query.SsQuery;

import java.util.List;

public interface SsMessageTagService {

    List<SsMessageTagDto> list(SsQuery query);

    int deleteByID(SsQuery query);

    int update(SsMessageTagDto ssMessageTagDto);

    int insert(SsMessageTagDto ssMessageTagDto);
}
