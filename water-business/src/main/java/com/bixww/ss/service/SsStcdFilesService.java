package com.bixww.ss.service;

import com.bixww.ss.dto.SsStcdFilesDto;
import com.bixww.ss.query.SsStcdFilesQuery;

import java.util.List;

public interface SsStcdFilesService {

    List<SsStcdFilesDto> list(SsStcdFilesQuery query);

    int save(SsStcdFilesDto ssStcdFilesDto);

    int delete(SsStcdFilesQuery query);

    int update(SsStcdFilesDto ssStcdFilesDto);

    int deleteMultiple(List<Integer> idList);
}
