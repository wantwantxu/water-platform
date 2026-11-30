package com.bixww.ss.model;

import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.util.Date;
@Data
public class SsWarn {

    @TableId
    private long id;
    private String stationId;
    private Date tm;
    private Double rtValue;
    private Double warnValue;
    private String type;
    private String statisType;
    private String status;

}
