package com.bixww.ss.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bixww.ss.dto.SsStationPushConfigDto;
import com.bixww.ss.model.SsStationPushConfig;
import com.bixww.ss.query.SsStationPushConfigQuery;

import java.util.ArrayList;
import java.util.List;

public interface SsStationPushConfigService  {

    List<SsStationPushConfigDto> list (SsStationPushConfigQuery query);


    Integer update(SsStationPushConfig query);

    Integer delete(ArrayList<String> idList);

    Integer insert(List<SsStationPushConfig> query);
}
