package com.bixww.forecast.giuh.vo;


import com.bixww.forecast.giuh.model.RiverNet;
import com.bixww.forecast.objects.model.SsFcstObjects;

import java.util.List;

public class PointParamVo {
    private SsFcstObjects fcstObjects;
    private List<RiverNet> riverNetList;

    public SsFcstObjects getHygro() {
        return fcstObjects;
    }

    public void setHygro(SsFcstObjects fcstObjects) {
        this.fcstObjects = fcstObjects;
    }

    public List<RiverNet> getRiverNetList() {
        return riverNetList;
    }

    public void setRiverNetList(List<RiverNet> riverNetList) {
        this.riverNetList = riverNetList;
    }
}
