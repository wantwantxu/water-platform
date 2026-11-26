package com.bixww.ss.dto;

import lombok.Data;

/**
 * 功能描述: 数据同步Dto
 *
 * @Author: 王辉
 * @Date: 2024-05-21 15:05
 */
@Data
public class DataSynchronizationDto {

    private Integer id;

    /**
     *  报警类型
     **/
    private String msgType;

    /**
     *  测站编码
     **/
    private String warnScope;

    /**
     *  测站类型
     **/
    private String sttp;

    /**
     *  报警值
     **/
    private Double warnValue;

    /**
     *  同步数据类型(stRvfcchB:河道站防洪指标, stRsvrfcchB:库(湖)站防洪指标, stRsvrfsrB:库(湖)站迅限水位)
     **/
    private String dataSynchronizationType;
}
