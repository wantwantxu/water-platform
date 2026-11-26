package com.bixww.threshold.model;

import com.baomidou.mybatisplus.annotation.IdType;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableId;
import java.io.Serializable;

/**
 * 报警配置与通知规则关联表;
 * @date : 2025-6-6
 */
@ApiModel(value = "报警配置与通知规则关联表",description = "")
@TableName("ss_rel_configWarn_notifyRule")
public class SsRelConfigWarnNotifyRule implements Serializable,Cloneable{
    /** ID */
    @ApiModelProperty(name = "ID",notes = "")
    @TableId(type = IdType.AUTO)
    private Integer id ;
    /** 报警配置ID */
    @ApiModelProperty(name = "报警配置ID",notes = "")
    private Integer configwarnId ;
    /** 通知规则ID */
    @ApiModelProperty(name = "通知规则ID",notes = "")
    private Integer notifyruleId ;

    /** ID */
    public Integer getId(){
        return this.id;
    }
    /** ID */
    public void setId(Integer id){
        this.id=id;
    }

    public Integer getConfigwarnId() {
        return configwarnId;
    }

    public void setConfigwarnId(Integer configwarnId) {
        this.configwarnId = configwarnId;
    }

    public Integer getNotifyruleId() {
        return notifyruleId;
    }

    public void setNotifyruleId(Integer notifyruleId) {
        this.notifyruleId = notifyruleId;
    }
}