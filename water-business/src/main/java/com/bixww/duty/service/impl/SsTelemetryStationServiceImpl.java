package com.bixww.duty.service.impl;

import com.bixww.duty.mapper.SsTelemetryStationMapper;
import com.bixww.duty.model.SsTelemetryStation;
import com.bixww.duty.service.SsTelemetryStationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SsTelemetryStationServiceImpl implements SsTelemetryStationService {
    @Autowired
    private SsTelemetryStationMapper mapper;

    @Override
    public List<SsTelemetryStation> search(String keyword) {
        return mapper.search(keyword);
    }
}
