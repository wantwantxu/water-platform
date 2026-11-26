package com.bixww.ss.service;
import com.bixww.ss.model.SsStationK;
import com.bixww.ss.query.SsStcdQuery;
import javax.servlet.http.HttpServletResponse;
import java.util.List;

public interface SsStationKService {

    List<SsStationK> list(SsStcdQuery query);

    Integer updateSsStcdK(SsStationK ssStcdK);

    int delete(SsStcdQuery query);

    Integer insert(SsStationK ssStcdK);

    void exportData(HttpServletResponse response,SsStcdQuery query);
}
