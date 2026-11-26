package com.bixww.geosuite.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
@ConfigurationProperties(prefix = "platform.contour")
public class ShpProperties {

    private String defaultType;
    private String basePath;
    private String supportNames;
    private String fileName;

    public String getDefaultType() {
        return defaultType;
    }

    public void setDefaultType(String defaultType) {
        this.defaultType = defaultType;
    }

    public String getBasePath() {
        return basePath;
    }

    public void setBasePath(String basePath) {
        this.basePath = basePath;
    }

    public String getSupportNames() {
        return supportNames;
    }

    public void setSupportNames(String supportNames) {
        this.supportNames = supportNames;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public List<String> getSupportNamesList() {
        if (supportNames == null || supportNames.trim().isEmpty()) {
            return Collections.emptyList();
        }
        return Arrays.stream(supportNames.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }
}
