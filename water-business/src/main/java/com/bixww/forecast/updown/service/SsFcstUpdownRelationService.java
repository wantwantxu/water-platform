package com.bixww.forecast.updown.service;


import com.bixww.forecast.updown.model.SsFcstUpdownRelation;

import java.util.List;

public interface SsFcstUpdownRelationService {

    public int save(SsFcstUpdownRelation ssFcstUpdownRelation);

    public List<SsFcstUpdownRelation> list(SsFcstUpdownRelation ssFcstUpdownRelation);

    public List<SsFcstUpdownRelation> listLatestByDownStcd(String downStcd);
}
