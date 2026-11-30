package com.bixww.ss.model;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

@Data
public class SsHuananConfSyq {

    @TableId(value = "id",type = IdType.AUTO)
    private String id;
    private String weStcd;
    private String stcd;
    private String startDate;
    private String endDate;

}
