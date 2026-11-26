package com.bixww.sl.query;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@ApiModel("水库查询参数")
public class RsvrQueryParam {

    @ApiModelProperty("开始时间（必填）")
    private LocalDateTime startDate;

    @ApiModelProperty("结束时间（必填）")
    private LocalDateTime endDate;
    @ApiModelProperty("测站名称（模糊）")
    private String stnm;

    @ApiModelProperty("测站类型列表，如 ['RR','RZ']")
    private List<String> sttpList;

    @ApiModelProperty("行政区划代码")
    private String addvcd;

    @ApiModelProperty("指定测站编码（兼容旧前端单站查询）")
    private String stcd;

    @ApiModelProperty("指定测站编码列表")
    private List<String> stcdList;

    @ApiModelProperty("排序字段，如 tm")
    private String orderBy;

    @ApiModelProperty("排序方向 ASC/DESC")
    private String orderType;

    @ApiModelProperty("分页限制")
    private Integer limit;

    @ApiModelProperty("分页偏移")
    private Integer offset;

    public LocalDateTime getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDateTime startDate) {
        this.startDate = startDate;
    }

    public LocalDateTime getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDateTime endDate) {
        this.endDate = endDate;
    }
    public String getStnm() {
        return stnm;
    }

    public void setStnm(String stnm) {
        this.stnm = stnm;
    }

    public List<String> getSttpList() {
        return sttpList;
    }

    public void setSttpList(List<String> sttpList) {
        this.sttpList = sttpList;
    }

    public String getAddvcd() {
        return addvcd;
    }

    public void setAddvcd(String addvcd) {
        this.addvcd = addvcd;
    }

    public String getStcd() {
        return stcd;
    }

    public void setStcd(String stcd) {
        this.stcd = stcd;
    }

    public List<String> getStcdList() {
        return stcdList;
    }

    public void setStcdList(List<String> stcdList) {
        this.stcdList = stcdList;
    }

    public String getOrderBy() {
        return orderBy;
    }

    public void setOrderBy(String orderBy) {
        this.orderBy = orderBy;
    }

    public String getOrderType() {
        return orderType;
    }

    public void setOrderType(String orderType) {
        this.orderType = orderType;
    }

    public Integer getLimit() {
        return limit;
    }

    public void setLimit(Integer limit) {
        this.limit = limit;
    }

    public Integer getOffset() {
        return offset;
    }

    public void setOffset(Integer offset) {
        this.offset = offset;
    }
}