package com.bixww.ss.model;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

@TableName("SS_DUTY_USER")
public class SsDutyUser {

    @TableId(value ="id",type= IdType.AUTO)
    private String id;
    /**
     *姓名
     */
    private String fullName;
    /**
     *电话
     */
    private String tel;
    /**
     *行政区代码
     */
    private String addvcd;
    /**
     *行政区名称
     */
    private String addvnm;
    /**
     *类型
     */
    private String type;
    /**
     *备注
     */
    private String comments;
    /**
     *值班时间
     */
    private String dutyDate;
    /**
     *值班名称
     */
    private String deptName;
    /**
     * 岗位
     */
    private  String grade;

    /**
     * 地点
     */
    private String address;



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

    @Override
    public String toString() {
        return "SsDutyUser{" +
                "id='" + id + '\'' +
                ", fullName='" + fullName + '\'' +
                ", tel='" + tel + '\'' +
                ", addvcd='" + addvcd + '\'' +
                ", addvnm='" + addvnm + '\'' +
                ", type='" + type + '\'' +
                ", comments='" + comments + '\'' +
                ", dutyDate='" + dutyDate + '\'' +
                ", deptName='" + deptName + '\'' +
                ", grade='" + grade + '\'' +
                ", address='" + address + '\'' +
                '}';
    }
}
