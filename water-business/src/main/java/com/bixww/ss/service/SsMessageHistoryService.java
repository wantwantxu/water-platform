package com.bixww.ss.service;

import com.bixww.ss.dto.SsMessageHistoryDto;
import com.bixww.ss.query.SsMessageQuery;
import com.bixww.ss.query.SsQuery;

import java.util.List;

public interface SsMessageHistoryService {

    List<SsMessageHistoryDto> list(SsMessageQuery ssQuery);
}
