package com.bixww.ss.dto;

import lombok.Data;

import java.util.Date;

@Data
public class SsStcdFilesDto {

    private String stcd;
    private String stnm;
    private String filePath;
    private Date tm;
    private Integer id;
}
