package com.bixww.stats.query;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AreaRainfallQuery {
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private String dim;
}
