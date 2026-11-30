package com.bixww.ss.model;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("SS_PA_PROJECT_MANAGE")
public class SsPaProjectManage {
    @TableId(value ="id",type= IdType.AUTO)
    private Integer id;
    /**
     * 流域ID
     */
    private String bsnmId;
    /**
     * 方案名称
     */
    private String projectName;

    /**
     * 面PA系数
     */
    private String paCoefficiemnt;

    /**
     * 时间
     */
    private String tm;

}
