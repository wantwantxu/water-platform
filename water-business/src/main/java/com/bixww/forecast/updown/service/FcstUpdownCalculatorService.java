package com.bixww.forecast.updown.service;

import com.bixww.forecast.updown.dto.FcstResultDto;
import com.bixww.forecast.updown.model.SsFcstUpdownRelation;
import com.bixww.forecast.updown.query.FcstResultQuery;

import java.util.List;

public interface FcstUpdownCalculatorService {

    public int saveRelation(SsFcstUpdownRelation ssFcstUpdownRelation);

    public int updateRelation(SsFcstUpdownRelation ssFcstUpdownRelation);

    public int updateCalibration(SsFcstUpdownRelation ssFcstUpdownRelation);

    public List<FcstResultDto> listResult(FcstResultQuery query);

    public SsFcstUpdownRelation getByDownStcd(String downStcd);
}
