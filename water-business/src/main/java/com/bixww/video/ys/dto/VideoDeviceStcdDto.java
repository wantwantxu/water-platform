package com.bixww.video.ys.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@ApiModel(value = "视频站点信息")
public class VideoDeviceStcdDto {
    @ApiModelProperty(value = "id")
    private int id;
    @ApiModelProperty(value = "视频名称")
    private String videoName;
    @ApiModelProperty(value = "序列号")
    private String videoSerial;
    @ApiModelProperty(value = "类型")
    private String accessType;
    @ApiModelProperty(value = "通道号")
    private Integer channelNo;
    @ApiModelProperty(value = "播放地址")
    private String playAddress;
    @ApiModelProperty(value = "经度")
    private BigDecimal lgtd;
    @ApiModelProperty(value = "纬度")
    private BigDecimal lttd;

    @ApiModelProperty(value = "所属镇")
    private String town;
    @ApiModelProperty(value = "备注")
    private String comments;
    @ApiModelProperty(value = "所属单位名称")
    private String officeName;
    @ApiModelProperty(value = "河流id")
    private String riverId;

    @ApiModelProperty(value = "行政区代码")
    private String addvcd;

    @ApiModelProperty(value = "河流")
    private String rvnm;

    @ApiModelProperty(value = "河流")
    private String code;

    private String stcd;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getVideoName() {
        return videoName;
    }

    public void setVideoName(String videoName) {
        this.videoName = videoName;
    }

    public String getVideoSerial() {
        return videoSerial;
    }

    public void setVideoSerial(String videoSerial) {
        this.videoSerial = videoSerial;
    }

    public String getAccessType() {
        return accessType;
    }

    public void setAccessType(String accessType) {
        this.accessType = accessType;
    }

    public Integer getChannelNo() {
        return channelNo;
    }

    public void setChannelNo(Integer channelNo) {
        this.channelNo = channelNo;
    }

    public String getPlayAddress() {
        return playAddress;
    }

    public void setPlayAddress(String playAddress) {
        this.playAddress = playAddress;
    }

    public BigDecimal getLgtd() {
        return lgtd;
    }

    public void setLgtd(BigDecimal lgtd) {
        this.lgtd = lgtd;
    }

    public BigDecimal getLttd() {
        return lttd;
    }

    public void setLttd(BigDecimal lttd) {
        this.lttd = lttd;
    }

    public String getTown() {
        return town;
    }

    public void setTown(String town) {
        this.town = town;
    }

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }

    public String getOfficeName() {
        return officeName;
    }

    public void setOfficeName(String officeName) {
        this.officeName = officeName;
    }

    public String getRiverId() {
        return riverId;
    }

    public void setRiverId(String riverId) {
        this.riverId = riverId;
    }

    public String getAddvcd() {
        return addvcd;
    }

    public void setAddvcd(String addvcd) {
        this.addvcd = addvcd;
    }

    public String getRvnm() {
        return rvnm;
    }

    public void setRvnm(String rvnm) {
        this.rvnm = rvnm;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getStcd() {
        return stcd;
    }

    public void setStcd(String stcd) {
        this.stcd = stcd;
    }
}
