package com.bixww.threshold.service;

import com.bixww.threshold.dto.ConfigWarnDTO;
import com.bixww.threshold.model.SsConfigWarn;
import com.bixww.duty.query.ConfigWarnQuery;

import java.util.List;

public interface SsConfigWarnService {
    SsConfigWarn getByStcdAndWarnType(String stcd, String warnType);
    SsConfigWarn getByStcdAndWarnTypeAndDuration(String stcd, String warnType, Integer duration);
    SsConfigWarn getById(Integer id);
    List<ConfigWarnDTO> listRelNotify(List<String> dataTypeList);

    List<ConfigWarnDTO> listRelNotify(List<String> dataTypeList, ConfigWarnQuery configWarnQuery);
    List<SsConfigWarn> list(List<String> dataTypeList);
    List<SsConfigWarn> list(ConfigWarnQuery configWarnQuery);
    int save(SsConfigWarn config);
    int saveAll(List<ConfigWarnDTO> list);
    int save(List<SsConfigWarn> list);
    int updateAll(List<ConfigWarnDTO> list);
    int delete(String stcd, List<String> warnType);
    int updateStatus(String stcd, List<String> warnType, int status);
}
