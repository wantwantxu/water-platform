package com.bixww.xcommon.util;

import cn.hutool.core.date.DateUtil;
import org.springframework.util.Assert;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;

/**
 * 日期工具类（线程安全增强版）
 * 兼容 hutool.DateUtil，统一时区 Asia/Shanghai
 */
public class DateUtils extends DateUtil {

    /** 默认时区（固定为中国时区，防止服务器时区不同引起问题） */
    private static final ZoneId DEFAULT_ZONE = ZoneId.of("Asia/Shanghai");

    /** 默认格式 */
    private static final String DEFAULT_DATE_PATTERN = "yyyy-MM-dd";
    private static final String DEFAULT_DATETIME_PATTERN = "yyyy-MM-dd HH:mm:ss";
    /** 默认日期格式：yyyy-MM-dd（年-月-日） */
    public static final DateTimeFormatter DEFAULT_DATE_FORMAT = DateTimeFormatter.ofPattern(DEFAULT_DATE_PATTERN);
    /** 默认日期时间格式：yyyy-MM-dd HH:mm:ss（年-月-日 时:分:秒） */
    public static final DateTimeFormatter DEFAULT_DATETIME_FORMAT = DateTimeFormatter.ofPattern(DEFAULT_DATETIME_PATTERN);
    /** 默认时间格式：HH（24小时制） */
    public static final DateTimeFormatter DEFAULT_HOUR_FORMAT = DateTimeFormatter.ofPattern("HH");


    // ======================== 获取指定日期早8点 ========================
    /**
     * 获取当前时间，返回 String 类型
     * @return 格式化后的当前时间字符串
     */
    public static String now() {
        ZonedDateTime now = ZonedDateTime.now(DEFAULT_ZONE);
        return now.format(DEFAULT_DATETIME_FORMAT);
    }

    public static String getCurrentYear() {
        LocalDate nowDate = LocalDate.now(DEFAULT_ZONE);
        return String.valueOf(nowDate.getYear());
    }


    // 获取当前小时（24小时制，默认时区）
    public static String getCurrentHour() {
        LocalTime nowTime = LocalTime.now(DEFAULT_ZONE);
        return nowTime.format(DEFAULT_HOUR_FORMAT);
    }

    /**
     * 获取今天早8点（Date类型）
     */
    public static Date getToday8AM() {
        return getDay8AM(LocalDate.now(DEFAULT_ZONE));
    }

    /**
     * 获取今天早8点（String类型，格式 yyyy-MM-dd HH:mm:ss）
     */
    public static String getToday8AMStr() {
        return format(getDay8AM(LocalDate.now(DEFAULT_ZONE)));
    }


    /**
     * 获取指定日期早8点（Date类型）
     */
    public static Date getDay8AM(LocalDate date) {
        if (date == null) return null;
        LocalDateTime dateTime8AM = date.atTime(8, 0, 0);
        return toDate(dateTime8AM);
    }

    /**
     * 获取指定天8时时间
     *
     * @param date 日期
     * @return 获得该日期的开始
     */
    public static Date getDay8h(Date date) {
        if (date == null) return null;
        LocalDate localDate = date.toInstant().atZone(DEFAULT_ZONE).toLocalDate();
        LocalDateTime day8AM = localDate.atTime(8, 0, 0);
        return Date.from(day8AM.atZone(DEFAULT_ZONE).toInstant());
    }

    /**
     * 将字符串解析为 LocalDate，默认格式 yyyy-MM-dd
     *
     * @param dateStr 日期字符串
     * @return LocalDate 对象，如果为空或格式不对返回 null
     */
    public static LocalDate parseToLocalDate(String dateStr) {
        return parseToLocalDate(dateStr, DEFAULT_DATE_PATTERN);
    }

    /**
     * 将字符串解析为 LocalDate，自定义格式
     *
     * @param dateStr 日期字符串
     * @param pattern 格式，如 yyyy-MM-dd
     * @return LocalDate 对象，如果为空或格式不对返回 null
     */
    public static LocalDate parseToLocalDate(String dateStr, String pattern) {
        if (dateStr == null || dateStr.trim().isEmpty()) return null;
        try {
            return LocalDate.parse(dateStr, DateTimeFormatter.ofPattern(pattern));
        } catch (Exception e) {
            throw new IllegalArgumentException("日期解析失败：" + dateStr + "，格式：" + pattern, e);
        }
    }

    /**
     * LocalDate 转字符串，默认格式 yyyy-MM-dd
     */
    public static String format(LocalDate localDate) {
        if (localDate == null) return "";
        return localDate.format(DEFAULT_DATE_FORMAT);
    }

    /**
     * LocalDate 转字符串，自定义格式
     */
    public static String format(LocalDate localDate, String pattern) {
        if (localDate == null) return "";
        return localDate.format(DateTimeFormatter.ofPattern(pattern));
    }

// ======================== LocalDateTime -> LocalDate ========================
    public static LocalDate toLocalDate(Date date) {
        if (date == null) return null;
        return date.toInstant().atZone(DEFAULT_ZONE).toLocalDate();
    }

    /**
     * LocalDateTime 转 LocalDate
     */
    public static LocalDate toLocalDate(LocalDateTime localDateTime) {
        if (localDateTime == null) return null;
        return localDateTime.toLocalDate();
    }

    // ======================== LocalDateTime <-> String ========================

    public static LocalDateTime parseToLocalDateTime(String dateTimeStr) {
        return parseToLocalDateTime(dateTimeStr, DEFAULT_DATETIME_PATTERN);
    }

    public static LocalDateTime parseToLocalDateTime(String dateTimeStr, String pattern) {
        if (dateTimeStr == null || dateTimeStr.trim().isEmpty()) return null;
        try {
            return LocalDateTime.parse(dateTimeStr, DateTimeFormatter.ofPattern(pattern));
        } catch (Exception e) {
            throw new IllegalArgumentException("时间解析失败：" + dateTimeStr + "，格式：" + pattern, e);
        }
    }

    public static String format(LocalDateTime localDateTime) {
        return format(localDateTime, DEFAULT_DATETIME_PATTERN);
    }

    public static String format(LocalDateTime localDateTime, String pattern) {
        if (localDateTime == null) return "";
        return localDateTime.format(DateTimeFormatter.ofPattern(pattern));
    }

    // ======================== Date <-> LocalDateTime ========================

    public static LocalDateTime toLocalDateTime(Date date) {
        if (date == null) return null;
        return date.toInstant().atZone(DEFAULT_ZONE).toLocalDateTime();
    }

    public static Date toDate(LocalDateTime localDateTime) {
        if (localDateTime == null) return null;
        return Date.from(localDateTime.atZone(DEFAULT_ZONE).toInstant());
    }

    public static Date toDate(LocalDate date) {
        if (date == null) return null;
        return Date.from(date.atStartOfDay(DEFAULT_ZONE).toInstant());
    }

    // ======================== String <-> Date ========================

    public static Date parseToDate(String dateTimeStr) {
        return parseToDate(dateTimeStr, DEFAULT_DATETIME_PATTERN);
    }

    public static Date parseToDate(String dateTimeStr, String pattern) {
        LocalDateTime ldt = parseToLocalDateTime(dateTimeStr, pattern);
        return toDate(ldt);
    }

    public static String format(Date date) {
        return format(date, DEFAULT_DATETIME_PATTERN);
    }

    public static String format(Date date, String pattern) {
        if (date == null) return "";
        // 使用线程安全的 java.time 格式化
        return toLocalDateTime(date).format(DateTimeFormatter.ofPattern(pattern));
    }

    // ======================== 日期偏移 ========================

    public static Date addMinute(Date date, int amount) {
        return add(date, Calendar.MINUTE, amount);
    }

    public static Date addHour(Date date, int amount) {
        return add(date, Calendar.HOUR_OF_DAY, amount);
    }

    public static Date addDay(Date date, int amount) {
        return add(date, Calendar.DAY_OF_MONTH, amount);
    }

    public static Date addMonth(Date date, int amount) {
        return add(date, Calendar.MONTH, amount);
    }

    private static Date add(Date date, int field, int amount) {
        Calendar c = Calendar.getInstance(TimeZone.getTimeZone(DEFAULT_ZONE));
        c.setTime(Optional.ofNullable(date).orElse(new Date()));
        c.add(field, amount);
        return c.getTime();
    }
    /**
     * 计算当期时间相差的日期
     *
     * @param field  日历字段.<br/>eg:Calendar.MONTH,Calendar.DAY_OF_MONTH,<br/>Calendar.HOUR_OF_DAY等.
     * @param amount 相差的数值
     * @return 计算后的日志
     */
    public static Date addDate(int field, int amount) {
        return addDate(null, field, amount);
    }

    /**
     * 计算当期时间相差的日期
     *
     * @param date   设置时间
     * @param field  日历字段.<br/>eg:Calendar.MONTH,Calendar.DAY_OF_MONTH,<br/>Calendar.HOUR_OF_DAY等.
     * @param amount 相差的数值
     * @return 计算后的日志
     */
    public static Date addDate(Date date, int field, int amount) {
        if (amount == 0) {
            return date;
        }
        Calendar c = Calendar.getInstance();
        if (date != null) {
            c.setTime(date);
        }
        c.add(field, amount);
        return c.getTime();
    }
    // ======================== 日期边界 ========================

    public static Date getDayBegin(Date date) {
        if (date == null) return null;
        Calendar c = Calendar.getInstance(TimeZone.getTimeZone(DEFAULT_ZONE));
        c.setTime(date);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTime();
    }

    public static Date getDayEnd(Date date) {
        if (date == null) return null;
        Calendar c = Calendar.getInstance(TimeZone.getTimeZone(DEFAULT_ZONE));
        c.setTime(date);
        c.set(Calendar.HOUR_OF_DAY, 23);
        c.set(Calendar.MINUTE, 59);
        c.set(Calendar.SECOND, 59);
        c.set(Calendar.MILLISECOND, 999);
        return c.getTime();
    }

    public static Date getDayBegin() {
        return getDayBegin(new Date());
    }

    public static Date getDayEnd() {
        return getDayEnd(new Date());
    }

    // ======================== 日期常用方法 ========================

    public static Date getYesterday() {
        return addDay(new Date(), -1);
    }

    public static Date getTomorrow() {
        return addDay(new Date(), 1);
    }

    public static String getTodayStr() {
        return format(new Date(), DEFAULT_DATE_PATTERN);
    }

    public static String getYesterdayStr() {
        return format(getYesterday(), DEFAULT_DATE_PATTERN);
    }

    public static Date getYesterdayBegin() {
        return getDayBegin(getYesterday());
    }

    public static Date getYesterdayEnd() {
        return getDayEnd(getYesterday());
    }

    public static String getNowStr() {
        return format(new Date(), DEFAULT_DATETIME_PATTERN);
    }

    // ======================== 周、月范围 ========================

    public static Date getWeekBegin() {
        LocalDate now = LocalDate.now(DEFAULT_ZONE);
        LocalDate monday = now.with(DayOfWeek.MONDAY);
        return toDate(monday.atStartOfDay());
    }

    public static Date getWeekEnd() {
        LocalDate now = LocalDate.now(DEFAULT_ZONE);
        LocalDate sunday = now.with(DayOfWeek.SUNDAY);
        return toDate(LocalDateTime.of(sunday, LocalTime.MAX));
    }

    public static Date getMonthBegin() {
        LocalDate now = LocalDate.now(DEFAULT_ZONE);
        return toDate(now.withDayOfMonth(1).atStartOfDay());
    }

    public static Date getMonthEnd() {
        LocalDate now = LocalDate.now(DEFAULT_ZONE);
        return toDate(LocalDateTime.of(now.withDayOfMonth(now.lengthOfMonth()), LocalTime.MAX));
    }

    // ======================== 时间差 ========================

    public static long diffSeconds(Date start, Date end) {
        return ChronoUnit.SECONDS.between(toLocalDateTime(start), toLocalDateTime(end));
    }

    public static long diffMinutes(Date start, Date end) {
        return ChronoUnit.MINUTES.between(toLocalDateTime(start), toLocalDateTime(end));
    }

    public static long diffHours(Date start, Date end) {
        return ChronoUnit.HOURS.between(toLocalDateTime(start), toLocalDateTime(end));
    }

    public static long diffDays(Date start, Date end) {
        return ChronoUnit.DAYS.between(toLocalDateTime(start), toLocalDateTime(end));
    }

    // ======================== 判断 ========================

    public static boolean isSameDay(Date a, Date b) {
        if (a == null || b == null) return false;
        LocalDate d1 = toLocalDateTime(a).toLocalDate();
        LocalDate d2 = toLocalDateTime(b).toLocalDate();
        return d1.isEqual(d2);
    }

    public static boolean isToday(Date date) {
        return isSameDay(date, new Date());
    }

    public static boolean isBetween(Date beginTime, Date endTime) {
        Assert.notNull(beginTime, "开始时间不能为空");
        Assert.notNull(endTime, "结束时间不能为空");
        long now = System.currentTimeMillis();
        return now >= beginTime.getTime() && now <= endTime.getTime();
    }

    // ======================== LocalDateTime 格式转换 ========================

    public static String convert(LocalDateTime localDateTime, String format) {
        if (localDateTime == null) return "";
        return localDateTime.format(DateTimeFormatter.ofPattern(format));
    }

    public static String convert(LocalDateTime localDateTime) {
        return convert(localDateTime, DEFAULT_DATETIME_PATTERN);
    }

    // ======================== LocalDate 方法 ========================

    /**
     * 获取当前日期时间
     */
    public static LocalDateTime nowLocalDateTime() {
        return LocalDateTime.now(DEFAULT_ZONE);
    }

    /**
     * 获取今天日期（LocalDate）
     */
    public static LocalDate currentDate() {
        return LocalDate.now(DEFAULT_ZONE);
    }

    public static LocalDate yesterdayDate() {
        return LocalDate.now(DEFAULT_ZONE).minusDays(1);
    }

    public static LocalDate tomorrowDate() {
        return LocalDate.now(DEFAULT_ZONE).plusDays(1);
    }


    /**
     * 获取指定日期的 LocalDateTime 开始时刻（00:00:00）
     */
    public static LocalDateTime startOfDay(LocalDate date) {
        if (date == null) return null;
        return date.atStartOfDay();
    }

    /**
     * 获取指定日期的 LocalDateTime 结束时刻（23:59:59.999）
     */
    public static LocalDateTime endOfDay(LocalDate date) {
        if (date == null) return null;
        return date.atTime(LocalTime.MAX);
    }


    /**
     * long 时间戳（毫秒） → LocalDateTime
     *
     * @param timestampMillis 毫秒时间戳，可为 null
     * @param zoneId          时区，为 null 则使用系统默认时区
     * @return LocalDateTime 或 null
     */
    public static LocalDateTime toLocalDateTime(Long timestampMillis, ZoneId zoneId) {
        if (timestampMillis == null) {
            return null;
        }
        // 使用 Objects.requireNonNullElse (JDK 9+) 的兼容写法
        ZoneId effectiveZone = (zoneId != null) ? zoneId : ZoneId.systemDefault();
        Instant instant = Instant.ofEpochMilli(timestampMillis);
        return LocalDateTime.ofInstant(instant, effectiveZone);
    }

    /**
     * 毫秒时间戳 → 中国时区（Asia/Shanghai）的 LocalDateTime
     */
    public static LocalDateTime toLocalDateTimeChina(Long timestampMillis) {
        return toLocalDateTime(timestampMillis, DEFAULT_ZONE);
    }
}
