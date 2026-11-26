package com.bixww.geosuite.config;

import com.bixww.xcommon.util.CollectionUtils;
import com.bixww.xcommon.util.DateUtils;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.io.File;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Component
@ConfigurationProperties(prefix = "platform.nc")
public class NcProperties {
    private Boolean enabled;
    private String hourDir;
    private String minuteDir;
    private String minuteTif;
    private String minutePng;
    private String sumDayPng;
    private String pngDir;
    private String tiffDir;
    private String clipShp;
    private String nullPng;
    private String processedFile;
    private String hourPng;
    private String sumHourPng;

    public String getSumHourPng() {
        return sumHourPng;
    }

    public void setSumHourPng(String sumHourPng) {
        this.sumHourPng = sumHourPng;
    }

    public String getHourPng() {
        return hourPng;
    }

    public void setHourPng(String hourPng) {
        this.hourPng = hourPng;
    }


    public String getSumDayPng() {
        return sumDayPng;
    }

    public void setSumDayPng(String sumDayPng) {
        this.sumDayPng = sumDayPng;
    }

    public String getNullPng() {
        return nullPng;
    }

    public void setNullPng(String nullPng) {
        this.nullPng = nullPng;
    }

    public Boolean getEnabled() {
        return enabled;
    }

    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    public String getMinutePng() {
        return minutePng;
    }

    public void setMinutePng(String minutePng) {
        this.minutePng = minutePng;
    }

    public String getMinuteTif() {
        return minuteTif;
    }

    public void setMinuteTif(String minuteTif) {
        this.minuteTif = minuteTif;
    }

    public String getHourDir() {
        return hourDir;
    }

    public void setHourDir(String hourDir) {
        this.hourDir = hourDir;
    }

    public String getMinuteDir() {
        return minuteDir;
    }

    public void setMinuteDir(String minuteDir) {
        this.minuteDir = minuteDir;
    }

    public String getPngDir() {
        return pngDir;
    }

    public void setPngDir(String pngDir) {
        this.pngDir = pngDir;
    }

    public String getTiffDir() {
        return tiffDir;
    }

    public void setTiffDir(String tiffDir) {
        this.tiffDir = tiffDir;
    }

    public String getClipShp() {
        return clipShp;
    }

    public void setClipShp(String clipShp) {
        this.clipShp = clipShp;
    }

    public String getProcessedFile() {
        return processedFile;
    }

    public void setProcessedFile(String processedFile) {
        this.processedFile = processedFile;
    }

    public String getPngProcessedFile() {
        return getPngDir() + "png_processed_files.txt";
    }

    public String getMinutePngProcessedFile() {
        return getMinuteDir() + "png_minute_processed_files.txt";
    }

    public String getMinuteTiffProcessedFile() {
        return getMinuteDir() + "tiff_minute_processed_files.txt";
    }

    public String getTiffProcessedFile() {
        return getTiffDir() + "tiff_processed_files.txt";
    }


    public String getHourNcAbsByYmd() {
        List<String> dirs = new ArrayList<>();
        dirs.add(getHourDir());
        dirs.add(DateUtils.getTodayStr());
        return CollectionUtils.join(dirs, File.separator);
    }

    public String getHourNcAbs() {
        List<String> dirs = new ArrayList<>();
        dirs.add(getHourDir());
        dirs.add(Integer.toString(DateUtils.year(new Date())));
        int hour = DateUtils.hour(new Date(), true);
        if (hour >= 6 && hour < 20) {
            // 昨天的目录
            dirs.add(DateUtils.format(DateUtils.yesterday(), "MMdd"));
            dirs.add("20");
        }

        if (hour > 0 && hour < 6) {
            // 昨天的目录
            dirs.add(DateUtils.format(DateUtils.yesterday(), "MMdd"));
            dirs.add("08");
        }

        if (hour >= 20 && hour <= 23) {
            // 当天的目录
            dirs.add(DateUtils.format(new Date(), "MMdd"));
            dirs.add("08");
        }
        return CollectionUtils.join(dirs, File.separator);
    }

    /**
     * 获取时间偏移后的目录路径（仅根据当前时间是否超过 8:18 决定目录）
     *
     * @param subtractMinutes 需要减去的分钟数（保留参数，但不参与逻辑判断）
     * @return 包含路径的列表（仅包含一个目录：今天或昨天）
     */
    public String getMinuteNcAbs(int subtractMinutes) {
        ZoneId zone = ZoneId.systemDefault();
        LocalDateTime now = LocalDateTime.now(zone);
        // 判断当前时间是否 >= 8:18
        boolean isAfterCutOff = !now.toLocalTime().isBefore(LocalTime.of(8, 18));

        if (isAfterCutOff) {
            return buildPath(now);
        }
        return buildPath(now.minusDays(1));
    }

    /**
     * 构建文件路径
     */
    private String buildPath(LocalDateTime time) {
        List<String> pathSegments = new ArrayList<>();
        pathSegments.add(getMinuteDir());
        pathSegments.add(Integer.toString(time.getYear()));
        pathSegments.add(time.format(DateTimeFormatter.ofPattern("MMdd")));
        return CollectionUtils.join(pathSegments, File.separator);
    }
}