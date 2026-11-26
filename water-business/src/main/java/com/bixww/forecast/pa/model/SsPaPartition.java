package com.bixww.forecast.pa.model;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("ss_pa_partition")
public class SsPaPartition {
    @TableId(value ="id",type= IdType.AUTO)
    private Integer id;
    //方案Id
    private Integer planId;
    /**
     * 名称
     */
    private String partitionName;

    /**
     * 系数
     */
    private String partitionWeight;


}
