package com.bixww.ss.model;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("SS_PA_AREA")
public class SspaArea {
    @TableId(value ="id",type= IdType.AUTO)
    private Integer id;
    //方案Id
    private String projectId;
//    //流域Id
//    private String bsnmId;

    /**
     * 区域名称
     */
    private String areaName;

    /**
     * 区域系数
     */
    private String areaCoefficient;


}
