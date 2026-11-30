package com.bixww.ss.service;

import com.bixww.ss.dto.SsMessageConfigDto;
import com.bixww.ss.query.SsMessageQuery;
import com.bixww.ss.query.SsQuery;

import java.util.ArrayList;
import java.util.List;

public interface SsMessageConfigService {

    List<SsMessageConfigDto> list(SsMessageQuery query);

    int deleteMultiple(ArrayList<String> idList);

    int deleteByID(SsQuery query);

    int update(SsMessageConfigDto ssMessageConfigDto);

    int insert(SsMessageConfigDto ssMessageConfigDto);

    Integer insertAll(SsMessageConfigDto ssMessageConfigDto);


    List<String> selectNameList(SsMessageConfigDto ssMessageConfigDto);
}
