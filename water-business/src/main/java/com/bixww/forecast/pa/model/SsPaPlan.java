package com.bixww.forecast.pa.model;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("ss_pa_plan")
public class SsPaPlan {
    @TableId(value ="id",type= IdType.AUTO)
    private Integer id;
    /**
     * 流域ID
     */
    private String basinId;
    /**
     * 方案名称
     */
    private String planName;
    /**
     * 时间
     */
    private String tm;
}
