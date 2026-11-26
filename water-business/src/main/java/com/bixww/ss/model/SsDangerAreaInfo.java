package com.bixww.ss.model;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.bixww.ss.query.StQuery;
import lombok.Data;

import java.io.Serializable;

@Data
@TableName("SS_DANGERAREA_INFO")
public class SsDangerAreaInfo implements Serializable {

   private static final long serialVersionUID = 1L;

    @TableId(value ="id",type= IdType.AUTO)
    private Integer id;

    private String name;

    private String addvcd;

    private Double lgtd;

    private Double lttd;

    private String addvnm;

    private String prepareTransfer;

    private String immediatelyTransfer;

    private String stcd;

    private String convergeIntv;

    /**
     *  山洪沟名称
     **/
    private String ditchName;

    /**
     *  风险等级
     **/
    private String riskLevel;


    public SsDangerAreaInfo() {
    }

    public static long getSerialVersionUID() {
        return serialVersionUID;
    }

    // public Integer getId() {
    //     return id;
    // }
    //
    // public void setId(Integer id) {
    //     this.id = id;
    // }
    //
    // public String getName() {
    //     return name;
    // }
    //
    // public void setName(String name) {
    //     this.name = name;
    // }
    //
    // public String getAddvcd() {
    //     return addvcd;
    // }
    //
    // public void setAddvcd(String addvcd) {
    //     this.addvcd = addvcd;
    // }
    //
    // public Double getLgtd() {
    //     return lgtd;
    // }
    //
    // public void setLgtd(Double lgtd) {
    //     this.lgtd = lgtd;
    // }
    //
    // public Double getLttd() {
    //     return lttd;
    // }
    //
    // public void setLttd(Double lttd) {
    //     this.lttd = lttd;
    // }
    //
    // public String getAddvnm() {
    //     return addvnm;
    // }
    //
    // public void setAddvnm(String addvnm) {
    //     this.addvnm = addvnm;
    // }
    //
    // public String getPrepareTransfer() {
    //     return prepareTransfer;
    // }
    //
    // public void setPrepareTransfer(String prepareTransfer) {
    //     this.prepareTransfer = prepareTransfer;
    // }
    //
    // public String getImmediatelyTransfer() {
    //     return immediatelyTransfer;
    // }
    //
    // public void setImmediatelyTransfer(String immediatelyTransfer) {
    //     this.immediatelyTransfer = immediatelyTransfer;
    // }
    //
    // public String getStcd() {
    //     return stcd;
    // }
    //
    // public void setStcd(String stcd) {
    //     this.stcd = stcd;
    // }
    //
    // public String getConvergeIntv() {
    //     return convergeIntv;
    // }
    //
    // public void setConvergeIntv(String convergeIntv) {
    //     this.convergeIntv = convergeIntv;
    // }
    //
    // public String getDitchName() {
    //     return ditchName;
    // }
    //
    // public void setDitchName(String ditchName) {
    //     this.ditchName = ditchName;
    // }
    //
    // public String getRiskLevel() {
    //     return riskLevel;
    // }
    //
    // public void setRiskLevel(String riskLevel) {
    //     this.riskLevel = riskLevel;
    // }
    //
    //
    // public StQuery getQuery(SsDangerAreaInfo ssDangerAreaInfo){
    //
    //     StQuery stQuery = new StQuery();
    //     stQuery.setId(ssDangerAreaInfo.getId());
    //     stQuery.setName(ssDangerAreaInfo.getName());
    //     stQuery.setAddvcd(ssDangerAreaInfo.getAddvcd());
    //     stQuery.setLgtd(ssDangerAreaInfo.getLgtd());
    //     stQuery.setLttd(ssDangerAreaInfo.getLttd());
    //     stQuery.setAddvnm(ssDangerAreaInfo.getAddvnm());
    //     stQuery.setPrepareTransfer(ssDangerAreaInfo.getPrepareTransfer());
    //     stQuery.setImmediatelyTransfer(ssDangerAreaInfo.getImmediatelyTransfer());
    //
    //     return stQuery;
    // }
    //
    // @Override
    // public String toString() {
    //     return "SsDangerAreaInfo{" +
    //             "id='" + id + '\'' +
    //             ", name='" + name + '\'' +
    //             ", addvcd='" + addvcd + '\'' +
    //             ", lgtd=" + lgtd +
    //             ", lttd=" + lttd +
    //             ", addvnm='" + addvnm + '\'' +
    //             ", prepareTransfer='" + prepareTransfer + '\'' +
    //             ", immediatelyTransfer='" + immediatelyTransfer + '\'' +
    //             ", stcd='" + stcd + '\'' +
    //             ", convergeIntv='" + convergeIntv + '\'' +
    //             ", ditchName='" + ditchName + '\'' +
    //             ", riskLevel='" + riskLevel + '\'' +
    //             '}';
    // }
}
