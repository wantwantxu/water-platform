package com.bixww.forecast.giuh.dto;

// 新建参数对象
public class LandformParams {
    private Double rc;   // 初损
    private Double fc;   // 贯穿损失
    private Double k;    // IUH参数K
    private Double a;    // IUH参数A
    private Double area; // 流域面积

    // getter/setter
    public Double getRc() { return rc; }
    public void setRc(Double rc) { this.rc = rc; }
    public Double getFc() { return fc; }
    public void setFc(Double fc) { this.fc = fc; }
    public Double getK() { return k; }
    public void setK(Double k) { this.k = k; }
    public Double getA() { return a; }
    public void setA(Double a) { this.a = a; }
    public Double getArea() { return area; }
    public void setArea(Double area) { this.area = area; }
}
