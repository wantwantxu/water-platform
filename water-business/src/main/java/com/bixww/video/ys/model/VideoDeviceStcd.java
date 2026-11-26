package com.bixww.video.ys.model;

import com.baomidou.mybatisplus.annotation.TableName;

@TableName("BIXWW_VIDEO_DEVICE_STCD")
public class VideoDeviceStcd {
    private Integer videoDeviceId;
    private String stcd;

    public Integer getVideoDeviceId() {
        return videoDeviceId;
    }

    public void setVideoDeviceId(Integer videoDeviceId) {
        this.videoDeviceId = videoDeviceId;
    }

    public String getStcd() {
        return stcd;
    }

    public void setStcd(String stcd) {
        this.stcd = stcd;
    }
}
