package com.bixww.ss.service;
import com.bixww.ss.model.SsHuananLog;
import com.bixww.ss.query.SsHuananLogQuery;
import java.util.List;

public interface SsHuananLogService {

    List<SsHuananLog> list(SsHuananLogQuery query);
}
