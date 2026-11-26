package com.bixww.notify.notifyRule.service;

import com.bixww.notify.notifyRule.dto.DutyImportDTO;
import com.bixww.notify.notifyRule.model.SsDutySchedule;
import com.bixww.notify.notifyRule.query.DutyScheduleQuery;

import java.util.Date;
import java.util.List;
import java.util.Map;

public interface SsDutyScheduleService {
    List<SsDutySchedule> getByDateAndPersonnelId(Date scheduleDate, Integer personnelId);
    List<SsDutySchedule> listDutyPersonnel();
    SsDutySchedule get(Integer id);
    List<SsDutySchedule> list(DutyScheduleQuery query);
    int save(SsDutySchedule tag);
    int update(SsDutySchedule tag);
    int delete(Integer id);
    List<Map<String, Object>> dynamicConvertToPivotTable(List<SsDutySchedule> records);
    void saveImportData(DutyImportDTO dto, Date scheduleDate);
}
