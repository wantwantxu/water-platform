package com.bixww.ss.model;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("SS_EMERGENCY_PLAN")
public class SsEmergencyPlan {

    @TableId(value ="id",type= IdType.AUTO)
    private Integer id;
    /**
     * 测站名称
     */
    private String stnm;
    /**
     * 行政区
     */
    private String area;

    private String addvcd;
    /**
     * 编制单位
     */
    private String organizationUnit;
    /**
     * 审批部门
     */
    private String examineDepartment;
    /**
     * 审批文号
     */
    private String examineReference;
    /**
     * 审批日期
     */
    private Date examineDate;
    /**
     * 发布日期
     */
    private Date issueDate;
    /**
     * 有效日期
     */
    private Date validDate;
    /**
     * 防汛抢险应急预案
     */
    private  String emergencyPlanUrl;
    /**
     *批复文件
     */
    private  String approvalDocumentUrl;

    @Override
    public String toString() {
        return "SsEmergencyPlan{" +
                "id='" + id + '\'' +
                ", stnm='" + stnm + '\'' +
                ", area='" + area + '\'' +
                ", addvcd='" + addvcd + '\'' +
                ", organizationUnit='" + organizationUnit + '\'' +
                ", examineDepartment='" + examineDepartment + '\'' +
                ", examineReference='" + examineReference + '\'' +
                ", examineDate=" + examineDate +
                ", issueDate=" + issueDate +
                ", validDate=" + validDate +
                ", emergencyPlanUrl='" + emergencyPlanUrl + '\'' +
                ", approvalDocumentUrl='" + approvalDocumentUrl + '\'' +
                '}';
    }

}
