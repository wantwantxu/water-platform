package com.bixww.ss.model;

import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

@Data
public class SsStcdDamage {

    @TableId
    private String stcd;

    private String stnm;
    private String damageStatus;

}
