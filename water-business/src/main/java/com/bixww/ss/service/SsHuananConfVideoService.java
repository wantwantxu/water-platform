package com.bixww.ss.service;
import com.bixww.ss.model.SsHuananConfVideo;
import com.bixww.ss.query.SsHuananConfVideoQuery;
import java.util.List;

public interface SsHuananConfVideoService {

    List<SsHuananConfVideo> list(SsHuananConfVideoQuery query);


    int deleteByID(SsHuananConfVideo ssHuananConfVideo);

    int update(SsHuananConfVideo ssHuananConfVideo);

    int insert(SsHuananConfVideo ssHuananConfVideo);
}
