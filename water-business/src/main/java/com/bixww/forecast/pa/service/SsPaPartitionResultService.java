package com.bixww.forecast.pa.service;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface SsPaPartitionResultService {

    BigDecimal calculatePartitionPa(Integer planId, Integer partitionId, LocalDate calcDate, BigDecimal coefficient);

    void savePartitionResult(Integer planId, Integer partitionId, LocalDate calcDate, BigDecimal value);
}
