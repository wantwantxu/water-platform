package com.bixww.ss.service;

import com.bixww.ss.dto.SsReservoirDto;
import com.bixww.ss.query.SsReservoirQuery;

import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.List;

public interface SsReservoirService {

    int delete(SsReservoirQuery query);

    int deleteMultiple(ArrayList<String> stcdList);

    int update(SsReservoirDto ssReservoirDto);

    List<SsReservoirDto> getOne(SsReservoirQuery query);

    void exportData(HttpServletResponse response, SsReservoirQuery query);

}
