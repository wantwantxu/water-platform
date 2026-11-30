package com.bixww.ss.service;

import com.bixww.ss.dto.SsMessageWechatDto;
import com.bixww.ss.query.SsQuery;

import java.util.ArrayList;
import java.util.List;

public interface SsMessageWechatService {

    List<SsMessageWechatDto> list(SsQuery query);

    int deleteMultiple(ArrayList<String> idList);

    int deleteByID(SsQuery query);

    int update(SsMessageWechatDto ssMessageWechatDto);

    int insert(SsMessageWechatDto ssMessageWechatDto);
}
