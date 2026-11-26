package com.bixww.notify.notifyRule.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.ArrayList;
import java.util.List;

@ApiModel("Excel导入结果")
public class ImportResultDTO {
    @ApiModelProperty("导入成功数量")
    private int successCount;
    
    @ApiModelProperty("导入失败数量")
    private int errorCount;
    
    @ApiModelProperty("错误详情列表")
    private List<ImportRowErrorDTO> errors;
    
    @ApiModelProperty("总耗时(毫秒)")
    private long costTime;
    
    public ImportResultDTO() {
        this.errors = new ArrayList<>();
    }

    public int getSuccessCount() {
        return successCount;
    }

    public void setSuccessCount(int successCount) {
        this.successCount = successCount;
    }

    public int getErrorCount() {
        return errorCount;
    }

    public void setErrorCount(int errorCount) {
        this.errorCount = errorCount;
    }

    public List<ImportRowErrorDTO> getErrors() {
        return errors;
    }

    public void setErrors(List<ImportRowErrorDTO> errors) {
        this.errors = errors;
    }

    public long getCostTime() {
        return costTime;
    }

    public void setCostTime(long costTime) {
        this.costTime = costTime;
    }
}