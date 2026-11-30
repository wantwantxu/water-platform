package com.bixww.ss.service;

import com.bixww.ss.dto.SsMessagePersonDto;
import com.bixww.ss.query.SsQuery;

import java.util.ArrayList;
import java.util.List;

public interface SsMessagePersonService {

    List<SsMessagePersonDto> list(SsQuery query);

    int deleteMultiple(ArrayList<String> idList);

    int deleteByID(SsQuery query);

    int update(SsMessagePersonDto ssMessagePersonDto);

    int insert(SsMessagePersonDto ssMessagePersonDto);

    // 用户标签修改信息
    int batchTagging(SsMessagePersonDto ssMessagePersonDto);

    //批量移除用户标签
    int batchUnTagging(SsMessagePersonDto ssMessagePersonDto);
}
