package com.bixww.weixin.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;
import java.util.Date;

@TableName("SS_USERS_STATIONS")
public class WxUserStations implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId
    private String id;
    @TableField
    private String userId;
    @TableField
    private String stcd;
    private Date tm;
    private String status;

    public WxUserStations() {}
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getStcd() { return stcd; }
    public void setStcd(String stcd) { this.stcd = stcd; }
    public Date getTm() { return tm; }
    public void setTm(Date tm) { this.tm = tm; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
