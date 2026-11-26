package com.bixww.ss.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@ApiModel(value = "报警配置")
@Data
public class SsWarnConfigDto {

    @ApiModelProperty(value = "id")
    private String id;

    @ApiModelProperty(value = "报警类型")
    private String msgType;

    @ApiModelProperty(value = "报警范围")
    private String warnScope;

    @ApiModelProperty(value = "测站名称")
    private String stationName;

    @ApiModelProperty(value = "运算符")
    private String operatorType;

    @ApiModelProperty(value = "报警值")
    private Double warnValue;

    @ApiModelProperty(value = "通知平台")
    private String notificationPlatform;

    @ApiModelProperty(value = "通知人员")
    private String notifyingOfficer;

    private String stnm;

    private String sttp;

    private List<String> stcdList;

    @ApiModelProperty("通知方式")
    private String sendType;

    @ApiModelProperty("推送人员Id")
    private List<String> pushPersonnelList;

    @ApiModelProperty("推送人员名称")
    private List<String> pushPersonnelNameList;

    @ApiModelProperty("推送人员集合")
    private String pushPersonnel;

    @ApiModelProperty("推送人员Id集合")
    private List<Integer> idList;

    private String idStr;

    @ApiModelProperty("联系方式")
    private String contactInformation;

    @ApiModelProperty("联系人")
    private String pushPersonnelName;

    @ApiModelProperty("联系人姓名")
    private String receiptPersonStr;

    @ApiModelProperty("编辑时如果修改通知方式, 这个参数为通知方式的修改之前的参数值")
    private String oldSendType;

    @ApiModelProperty("区分内部人员外部人员")
    private String inside;
}
