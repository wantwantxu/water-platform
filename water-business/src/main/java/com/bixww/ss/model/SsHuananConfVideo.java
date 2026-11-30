package com.bixww.ss.model;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

@Data
public class SsHuananConfVideo {

    @TableId(value = "id",type = IdType.AUTO)
    private String id;
    private String weStcd;
    private String facilityOrder;
    private String type;

}
