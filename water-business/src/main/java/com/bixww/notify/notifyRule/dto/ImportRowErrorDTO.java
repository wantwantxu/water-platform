package com.bixww.notify.notifyRule.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

@ApiModel("行级错误详情")
public class ImportRowErrorDTO {
    @ApiModelProperty("行号(从1开始)")
    private int rowNum;
    
    @ApiModelProperty("原始数据(JSON格式)")
    private String rowData;
    
    @ApiModelProperty("错误原因")
    private String errorMsg;

    public ImportRowErrorDTO(int rowNum, String rowData, String errorMsg) {
        this.rowNum = rowNum;
        this.rowData = rowData;
        this.errorMsg = errorMsg;
    }

    public int getRowNum() {
        return rowNum;
    }

    public void setRowNum(int rowNum) {
        this.rowNum = rowNum;
    }

    public String getRowData() {
        return rowData;
    }

    public void setRowData(String rowData) {
        this.rowData = rowData;
    }

    public String getErrorMsg() {
        return errorMsg;
    }

    public void setErrorMsg(String errorMsg) {
        this.errorMsg = errorMsg;
    }
}