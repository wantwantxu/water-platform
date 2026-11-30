package com.bixww.weixin.util;

import java.sql.Date;
import java.time.*;
import java.time.format.DateTimeFormatter;

public class TimeUtil {
    public static final String DATE = "yyyy-MM-dd";
    public static final String DATE_FORMAT = "yyyy-MM-dd HH:mm:ss";

    public static String getDate() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern(DATE));
    }

    public static String getDateFormat() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern(DATE_FORMAT));
    }

    public static Date getSqlDate() {
        return Date.valueOf(LocalDate.now());
    }

    public static boolean dateCompare(String time) {
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        LocalDateTime localTime = LocalDateTime.parse(time, dtf);
        return LocalDateTime.now().isAfter(localTime);
    }
}
