package com.bixww.notify.notifyRule.dao;


import com.bixww.notify.notifyRule.model.SsPersonnelInfo;

import java.util.List;

public interface SsPersonnelInfoDao {

    List<SsPersonnelInfo> listByCurrentDate();
}
