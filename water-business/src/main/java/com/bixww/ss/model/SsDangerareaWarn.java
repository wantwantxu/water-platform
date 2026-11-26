package com.bixww.ss.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.bixww.ss.query.StQuery;
import lombok.Data;

import java.io.Serializable;

@Data
@TableName("SS_DANGERAREA_WARN")
public class SsDangerareaWarn implements Serializable {

   private static final long serialVersionUID = 1L;

    // 库中不是自增
    // @TableId(value ="id",type= IdType.AUTO)
    private Integer dangerareaId;

    private Integer intv;

    private String type;

    private Double warn;
}
