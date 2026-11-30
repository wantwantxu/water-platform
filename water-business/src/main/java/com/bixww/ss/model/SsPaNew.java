package com.bixww.ss.model;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("SS_PA_NEW")
public class SsPaNew {

    @TableId(value ="id",type= IdType.AUTO)
    private Integer id;
    /**
     * 测站编码
     */
    private String stcd;
    /**
     * 测站名称
     */
    private String stnm;
    /**
     * 雨量
     */
    private String dyp;

    /**
     * pa值
     */
    private String paValue;

    /**
     * 日期
     */
    private String tm;


    /**
     * 方案id
     */
    private String projectId;


    /**
     * 面平均PA
     */
    private String paMean;

    /**
     * 面平均PA(单站)
     */
    private String paOneMean;

}
