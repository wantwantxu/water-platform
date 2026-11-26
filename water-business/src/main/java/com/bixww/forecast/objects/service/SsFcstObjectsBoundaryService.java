package com.bixww.forecast.objects.service;


import com.bixww.forecast.objects.model.SsFcstObjectsBoundary;
import com.bixww.forecast.giuh.vo.FcstObjectsBoundaryVo;

import java.io.IOException;
import java.util.List;

public interface SsFcstObjectsBoundaryService {
    List<SsFcstObjectsBoundary> list();

    List<SsFcstObjectsBoundary> list(String objectsId);

}
