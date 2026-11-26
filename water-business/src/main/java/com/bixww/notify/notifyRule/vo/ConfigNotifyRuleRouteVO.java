package com.bixww.notify.notifyRule.vo;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;

/**
 * 通知路径表;
 * @author : http://www.chiner.pro
 * @date : 2025-6-24
 */
@ApiModel(value = "通知路径表",description = "")
@TableName("ss_rel_notifyRule_route")
public class ConfigNotifyRuleRouteVO implements Serializable,Cloneable{
    /** ID */
    @ApiModelProperty(name = "ID",notes = "")
    @TableId
    private Integer id ;
    /** 通知规则ID */
    @ApiModelProperty(name = "通知规则ID",notes = "")
    private Integer notifyRuleId ;
    /** 标签ID */
    @ApiModelProperty(name = "标签ID",notes = "")
    private Integer personnelTagId ;
    /** 通知方式 */
    @ApiModelProperty(name = "通知方式",notes = "")
    private String notifyMethod ;
    /** 通知级别 */
    @ApiModelProperty(name = "通知级别",notes = "")
    private Integer level ;

    /** 通知对象分类 */
    private String targetType;

    /** 升级等待时间（分钟） */
    private Integer escalationMinutes;

    /** ID */
    public Integer getId(){
        return this.id;
    }
    /** ID */
    public void setId(Integer id){
        this.id=id;
    }
    /** 通知规则ID */
    public Integer getNotifyRuleId(){
        return this.notifyRuleId;
    }
    /** 通知规则ID */
    public void setNotifyRuleId(Integer notifyRuleId){
        this.notifyRuleId=notifyRuleId;
    }
    /** 标签ID */
    public Integer getPersonnelTagId(){
        return this.personnelTagId;
    }
    /** 标签ID */
    public void setPersonnelTagId(Integer personnelTagId){
        this.personnelTagId=personnelTagId;
    }
    /** 通知方式 */
    public String getNotifyMethod(){
        return this.notifyMethod;
    }
    /** 通知方式 */
    public void setNotifyMethod(String notifyMethod){
        this.notifyMethod=notifyMethod;
    }
    /** 通知级别 */
    public Integer getLevel(){
        return this.level;
    }
    /** 通知级别 */
    public void setLevel(Integer level){
        this.level=level;
    }

    public String getTargetType() {
        return targetType;
    }

    public void setTargetType(String targetType) {
        this.targetType = targetType;
    }

    public Integer getEscalationMinutes() {
        return escalationMinutes;
    }

    public void setEscalationMinutes(Integer escalationMinutes) {
        this.escalationMinutes = escalationMinutes;
    }
}