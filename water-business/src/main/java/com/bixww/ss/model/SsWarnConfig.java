package com.bixww.ss.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@ApiModel(value = "报警配置")
@Data
@TableName("SS_WARN_CONFIG")
public class SsWarnConfig {

    @ApiModelProperty(value = "id")
    @TableId(value = "id",type = IdType.AUTO)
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
    private String pushPersonnel;

    public SsWarnConfig() {
    }

    public SsWarnConfig(String msgType, String warnScope, String operatorType, Double warnValue, String pushPersonnel) {
        this.msgType = msgType;
        this.warnScope = warnScope;
        this.operatorType = operatorType;
        this.warnValue = warnValue;
        this.pushPersonnel = pushPersonnel;
    }

}
