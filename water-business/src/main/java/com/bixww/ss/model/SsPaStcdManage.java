package com.bixww.ss.model;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("SS_PA_STCD_MANAGE")
public class SsPaStcdManage {
    @TableId(value ="id",type= IdType.AUTO)
    private Integer id;


    //方案Id
    private String projectId;
    //流域Id
    private String bsnmId;

    //分区Id
    private String areaId;
    /**
     * 测站编码
     */
    private String stcd;
    /**
     * 测站名称
     */
    private String stnm;
    /**
     * 面PA系数
     */
    private String paCoefficiemnt;
    /**
     * 最大值
     */
    private String maxValue;

    /**
     * 月份
     */
    private String mayK;//5月
    private String junK;//6月
    private String juiK;//7月
    private String augK;//8月
    private String sepK;//9月
    private String octK;//10月

}
