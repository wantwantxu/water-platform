package com.bixww.ss.service;

import com.bixww.ss.dto.SsMessageMailDto;
import com.bixww.ss.query.SsQuery;

import java.util.ArrayList;
import java.util.List;

public interface SsMessageMailService {

    List<SsMessageMailDto> list(SsQuery query);

    int deleteMultiple(ArrayList<String> idList);

    int deleteByID(SsQuery query);

    int update(SsMessageMailDto ssMessageMailDto);

    int insert(SsMessageMailDto ssMessageMailDto);
}
