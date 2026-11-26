package com.bixww.ss.dto;
import com.alibaba.excel.annotation.ExcelProperty;

public class SsDutyUserDto {

    @ExcelProperty(value = "ID")
    private String id;
    /**
     *姓名
     */
    @ExcelProperty(value = "姓名")
    private String fullName;
    /**
     *电话
     */
    @ExcelProperty(value = "电话")
    private String tel;
    /**
     *行政区代码
     */
    @ExcelProperty(value = "行政区代码")
    private String addvcd;
    /**
     *行政区名称
     */
    @ExcelProperty(value = "行政区名称")
    private String addvnm;
    /**
     *类型
     */
    @ExcelProperty(value = "类型")
    private String type;
    /**
     *备注
     */
    @ExcelProperty(value = "备注")
    private String comments;
    /**
     *值班时间
     */
    @ExcelProperty(value = "值班时间")
    private String dutyDate;
    /**
     *部门名称
     */
    @ExcelProperty(value = "部门名称")
    private String deptName;
    /**
     * 岗位
     */
    @ExcelProperty(value = "岗位")
    private  String grade;

    /**
     * 地点
     */
    @ExcelProperty(value = "地点")
    private String address;

    public SsDutyUserDto(){

    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getTel() {
        return tel;
    }

    public void setTel(String tel) {
        this.tel = tel;
    }

    public String getAddvcd() {
        return addvcd;
    }

    public void setAddvcd(String addvcd) {
        this.addvcd = addvcd;
    }

    public String getAddvnm() {
        return addvnm;
    }

    public void setAddvnm(String addvnm) {
        this.addvnm = addvnm;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }

    public String getDutyDate() {
        return dutyDate;
    }

    public void setDutyDate(String dutyDate) {
        this.dutyDate = dutyDate;
    }

    public String getDeptName() {
        return deptName;
    }

    public void setDeptName(String deptName) {
        this.deptName = deptName;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }
}
