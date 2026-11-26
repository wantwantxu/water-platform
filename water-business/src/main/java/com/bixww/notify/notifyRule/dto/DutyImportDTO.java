package com.bixww.notify.notifyRule.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import java.util.Date;

@ApiModel("值班记录导入DTO")
public class DutyImportDTO {
    @ExcelProperty(value = "日期", index = 0)
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @ApiModelProperty(value = "值班日期", required = true)
    private Date dutyDate;

    @ExcelProperty(value = "姓名", index = 1)
    @NotBlank(message = "姓名不能为空")
    @ApiModelProperty(value = "人员姓名", required = true)
    private String fullName;

    @ExcelProperty(value = "角色", index = 2)
    @ApiModelProperty(value = "值班角色(LEADER:带班领导, MAIN:主班, DEPUTY:副班)", required = true)
    private String dutyRole;

    @ExcelProperty(value = "联系电话", index = 3)
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    @ApiModelProperty(value = "联系电话", required = true)
    private String phone;

    public Date getDutyDate() {
        return dutyDate;
    }

    public void setDutyDate(Date dutyDate) {
        this.dutyDate = dutyDate;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getDutyRole() {
        return dutyRole;
    }

    public void setDutyRole(String dutyRole) {
        this.dutyRole = dutyRole;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
}