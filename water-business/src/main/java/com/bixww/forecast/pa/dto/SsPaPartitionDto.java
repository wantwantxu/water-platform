package com.bixww.forecast.pa.dto;
import lombok.Data;

@Data
public class SsPaPartitionDto {

    private String id;
    //方案Id
    private String projectId;
//    //流域Id
//    private String bsnmId;

    /**
     * 区域名称
     */
    private String areaName;

    /**
     * 区域系数
     */
    private String areaCoefficient;
}
