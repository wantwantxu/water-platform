package com.bixww.notify.notifyRule.dto;

import com.alibaba.excel.annotation.ExcelProperty;

public class DutyExportDTO {
    @ExcelProperty("日期")
    private String dutyDate;
    
    @ExcelProperty("带班领导")
    private String leader;
    
    @ExcelProperty("主班")
    private String mainDuty;
    
    @ExcelProperty("副班")
    private String deputyDuty;

    public String getDutyDate() {
        return dutyDate;
    }

    public void setDutyDate(String dutyDate) {
        this.dutyDate = dutyDate;
    }

    public String getLeader() {
        return leader;
    }

    public void setLeader(String leader) {
        this.leader = leader;
    }

    public String getMainDuty() {
        return mainDuty;
    }

    public void setMainDuty(String mainDuty) {
        this.mainDuty = mainDuty;
    }

    public String getDeputyDuty() {
        return deputyDuty;
    }

    public void setDeputyDuty(String deputyDuty) {
        this.deputyDuty = deputyDuty;
    }
}