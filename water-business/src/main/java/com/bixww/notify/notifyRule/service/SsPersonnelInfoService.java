package com.bixww.notify.notifyRule.service;


import com.bixww.notify.notifyRule.model.SsPersonnelInfo;
import com.bixww.notify.notifyRule.query.PersonnelInfoQuery;

import java.util.List;

public interface SsPersonnelInfoService {
    SsPersonnelInfo getByNameAndPhone(String name, String phone);
    List<SsPersonnelInfo> list(PersonnelInfoQuery query);
    SsPersonnelInfo get(Integer id);
    int save(SsPersonnelInfo staff);
    int update(SsPersonnelInfo staff);
    int delete(Integer id);
}
