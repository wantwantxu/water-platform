package com.bixww.ss.service;

import com.bixww.ss.model.SsStcdDamage;
import com.bixww.ss.query.SsStcdDamageQuery;

import java.util.ArrayList;
import java.util.List;

public interface SsStcdDamageService {


    List<SsStcdDamage> list(SsStcdDamageQuery ssStcdDamageQuery);

    int insert(SsStcdDamageQuery ssStcdDamageQuery);

    int update(SsStcdDamageQuery ssStcdDamageQuery);

    int delete(SsStcdDamageQuery ssStcdDamageQuery);

    int deleteMultiple(ArrayList<String> stcds);


}
