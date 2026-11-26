package com.bixww.ss.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.math.BigDecimal;
import java.util.Map;

@ApiModel(value = "消息发送类")
public class ApiSendDto {
    @ApiModelProperty(value = "测站编码",required = true)
    private String stcd;
    @ApiModelProperty(value = "时间==> HH:MM",required = true)
    private String tm;
    @ApiModelProperty(value = "当前值（水位/雨量）",required = true)
    private BigDecimal rtData;
    @ApiModelProperty(value = "报警值",required = true)
    private BigDecimal warnData;
    @ApiModelProperty(value = "消息类型==> { 超警戒: outRiverWarn \n" +
            "            超保证: outRiverHWarn \n" +
            "            超汛限: outRsvrWarn \n" +
            "            超设计: outRsvrHWarn \n" +
            "            超校核: outRsvrHHWarn \n" +
            "            接近警戒: nearRiverWarn \n" +
            "            接近保证: nearRiverHWarn \n" +
            "            接近汛限: nearRsvrWarn \n" +
            "            接近设计: nearRsvrHWarn \n" +
            "            接近校核: nearRsvrHHWarn \n" +
            "            涨幅报警: trendWarn \n" +
            "            百分比报警: percentWarn \n" +
            "            缺报: noDataWarn \n" +
            "            1小时累计降雨报警: 1hRainWarn \n" +
            "            3小时累计降雨报警: 3hRainWarn \n" +
            "            6小时累计降雨报警: 6hRainWarn \n" +
            "            准备转移: readyTransferWarn \n" +
            "            立即转移: immediateTransferWarn \n" +
            "            生态流量: flowWarn \n" +
            "            缺报通知： lackWarn \n"+
            "            自定义: custom }",required = true)
    private String msgType;
    @ApiModelProperty(hidden=true)
    @JsonIgnore
    private String sendType;
    @ApiModelProperty(hidden=true)
    @JsonIgnore
    private String content;

    @ApiModelProperty(value = "是否自动发送：0是，1否",required = true)
    private String auto;

    @ApiModelProperty(hidden=true)
    @JsonIgnore
    private String smsTag;

    private String inside;

    public String getInside() {
        return inside;
    }

    public void setInside(String inside) {
        this.inside = inside;
    }

    @ApiModelProperty(value = "扩展参数）",required = true)
    private Map<String, Object> extParams;

    public Map<String, Object> getExtParams() {
        return extParams;
    }

    public void setExtParams(Map<String, Object> extParams) {
        this.extParams = extParams;
    }

    private String eventId;

    private String eventType;

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }



    public String getStcd() {
        return stcd;
    }

    public void setStcd(String stcd) {
        this.stcd = stcd;
    }

    public String getTm() {
        return tm;
    }

    public void setTm(String tm) {
        this.tm = tm;
    }

    public BigDecimal getRtData() {
        return rtData;
    }

    public void setRtData(BigDecimal rtData) {
        this.rtData = rtData;
    }

    public BigDecimal getWarnData() {
        return warnData;
    }

    public void setWarnData(BigDecimal warnData) {
        this.warnData = warnData;
    }

    public String getMsgType() {
        return msgType;
    }

    public void setMsgType(String msgType) {
        this.msgType = msgType;
    }

    public String getSendType() {
        return sendType;
    }

    public void setSendType(String sendType) {
        this.sendType = sendType;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getAuto() {
        return auto;
    }

    public void setAuto(String auto) {
        this.auto = auto;
    }

    public String getSmsTag() {
        return smsTag;
    }

    public void setSmsTag(String smsTag) {
        this.smsTag = smsTag;
    }

}
