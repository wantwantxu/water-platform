package com.bixww.ss.service;
import com.bixww.ss.model.SsHuananConfSyq;
import com.bixww.ss.query.SsHuananConfSyqQuery;
import java.util.List;

public interface SsHuananConfSyqService {

    List<SsHuananConfSyq> list(SsHuananConfSyqQuery query);


    int deleteByID(SsHuananConfSyq ssHuananConfSyq);

    int update(SsHuananConfSyq ssHuananConfSyq);

    int insert(SsHuananConfSyq ssHuananConfSyq);
}
