package com.bixww.forecast.pa.query;

import java.time.LocalDate;

public class PaKQuery {
    private Integer planId;
    private String stcd;
    private LocalDate date;

    public PaKQuery() {}

    public PaKQuery(Integer planId, String stcd, LocalDate date) {
        this.planId = planId;
        this.stcd = stcd;
        this.date = date;
    }

    // Getter & Setter
    public Integer getPlanId() { return planId; }
    public void setPlanId(Integer planId) { this.planId = planId; }

    public String getStcd() { return stcd; }
    public void setStcd(String stcd) { this.stcd = stcd; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
}
