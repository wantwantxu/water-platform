package com.bixww.notify.notifyRule.model;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

@TableName("SS_TAG")
public class SsTag {
    @TableId(type = IdType.AUTO)  // 自动增长的主键
    private Integer id;
    private String name;
    private String comments;
    /** 是否系统预置 **/
    private Boolean systemFlag;
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }

    public Boolean getSystemFlag() {
        return systemFlag;
    }

    public void setSystemFlag(Boolean systemFlag) {
        this.systemFlag = systemFlag;
    }
}
