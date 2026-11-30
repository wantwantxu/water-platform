package com.bixww.ss.model;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

@Data
public class SsHuananLog {
    @TableId(value = "id",type = IdType.AUTO)
    private String id;
    private String createTime;
    private String message;
}
