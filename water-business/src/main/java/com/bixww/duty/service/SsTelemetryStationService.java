package com.bixww.duty.service;

import com.bixww.duty.model.SsTelemetryStation;

import java.util.List;

public interface SsTelemetryStationService {
    List<SsTelemetryStation> search(String keyword);
}
