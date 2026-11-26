package com.bixww.notify.notifyRule.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;
import java.util.Date;

/**
 * 排班表;
 * @date : 2025-6-4
 */
@ApiModel(value = "排班表",description = "")
@TableName("ss_duty_schedule")
public class SsDutySchedule implements Serializable,Cloneable{
    /** ID */
    @ApiModelProperty(name = "ID",notes = "")
    @TableId(type = IdType.AUTO)
    private Integer id ;
    /** 值班日期 */
    @ApiModelProperty(name = "值班日期",notes = "")
    private Date tm ;
    /** 人员ID */
    @ApiModelProperty(name = "人员ID",notes = "")
    private Integer personnelId ;
    /** 人员姓名 */
    @ApiModelProperty(name = "人员姓名",notes = "")
    private String personnelName ;
    /** 人员电话 */
    @ApiModelProperty(name = "人员电话",notes = "")
    private String personnelTel ;
    /** 状态 */
    @ApiModelProperty(name = "状态",notes = "")
    private String status ;
    /** 实际开始时间 */
    @ApiModelProperty(name = "实际开始时间",notes = "")
    private Date actualStart ;
    /** 实际结束时间 */
    @ApiModelProperty(name = "实际结束时间",notes = "")
    private Date actualEnd ;
    /** 是否调班 */
    @ApiModelProperty(name = "是否调班",notes = "")
    private Integer isManuallyAdjusted ;
    /** 值班角色 */
    @ApiModelProperty(name = "值班角色",notes = "")
    private String dutyRole ;

    /** ID */
    public Integer getId(){
        return this.id;
    }
    /** ID */
    public void setId(Integer id){
        this.id=id;
    }
    /** 值班日期 */
    public Date getTm(){
        return this.tm;
    }
    /** 值班日期 */
    public void setTm(Date tm){
        this.tm=tm;
    }
    /** 人员ID */
    public Integer getPersonnelId(){
        return this.personnelId;
    }
    /** 人员ID */
    public void setPersonnelId(Integer personnelId){
        this.personnelId=personnelId;
    }
    /** 人员姓名 */
    public String getPersonnelName(){
        return this.personnelName;
    }
    /** 人员姓名 */
    public void setPersonnelName(String personnelName){
        this.personnelName=personnelName;
    }
    /** 人员电话 */
    public String getPersonnelTel(){
        return this.personnelTel;
    }
    /** 人员电话 */
    public void setPersonnelTel(String personnelTel){
        this.personnelTel=personnelTel;
    }
    /** 状态 */
    public String getStatus(){
        return this.status;
    }
    /** 状态 */
    public void setStatus(String status){
        this.status=status;
    }
    /** 实际开始时间 */
    public Date getActualStart(){
        return this.actualStart;
    }
    /** 实际开始时间 */
    public void setActualStart(Date actualStart){
        this.actualStart=actualStart;
    }
    /** 实际结束时间 */
    public Date getActualEnd(){
        return this.actualEnd;
    }
    /** 实际结束时间 */
    public void setActualEnd(Date actualEnd){
        this.actualEnd=actualEnd;
    }
    /** 是否调班 */
    public Integer getIsManuallyAdjusted(){
        return this.isManuallyAdjusted;
    }
    /** 是否调班 */
    public void setIsManuallyAdjusted(Integer isManuallyAdjusted){
        this.isManuallyAdjusted=isManuallyAdjusted;
    }

    public String getDutyRole() {
        return dutyRole;
    }

    public void setDutyRole(String dutyRole) {
        this.dutyRole = dutyRole;
    }
}