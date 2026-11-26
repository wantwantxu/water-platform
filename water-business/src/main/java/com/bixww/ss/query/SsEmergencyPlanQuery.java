package com.bixww.ss.query;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.util.Date;

@Data
public class SsEmergencyPlanQuery {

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

    private  String approvalDocumentUrl;

    private String addvcd;

}
