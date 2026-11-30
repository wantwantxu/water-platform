package com.bixww.forecast.singleforecast.service;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

final class SingleStationTimeParser {

    private static final DateTimeFormatter INPUT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private SingleStationTimeParser() {
    }

    static LocalDateTime parse(String value) {
        if (value == null || value.trim().isEmpty()) {
            return LocalDateTime.now().withMinute(0).withSecond(0).withNano(0);
        }
        try {
            return LocalDateTime.parse(value.trim(), INPUT);
        } catch (DateTimeParseException ignored) {
            try {
                return LocalDateTime.parse(value.trim(), ISO);
            } catch (DateTimeParseException ex) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "时间格式必须为 yyyy-MM-dd HH:mm");
            }
        }
    }

    static LocalDateTime required(String value, String name) {
        if (value == null || value.trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, name + " 不能为空");
        }
        return parse(value);
    }
}
