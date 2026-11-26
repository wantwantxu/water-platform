package com.bixww.xcommon.vo;

import org.hibernate.validator.constraints.Range;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

public class QueryParam implements Serializable {
    private String sortField;

    private String sortOrder;

    @NotNull(message = "页码不能为空")
    @Min(value = 1, message = "页码最小值为 1")
    private Integer current = 1;

    @NotNull(message = "每页条数不能为空")
    @Range(min = 1, max = 100, message = "条数范围为 [1, 100]")
    private Integer size = 10;

    public Integer getCurrent() {
        return current;
    }

    public QueryParam setCurrent(Integer current) {
        this.current = current;
        return this;
    }

    public Integer getSize() {
        return size;
    }

    public QueryParam setSize(Integer size) {
        this.size = size;
        return this;
    }

    public String getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(String sortOrder) {
        this.sortOrder = sortOrder;
    }

    public final int getOffset() {
        return (current - 1) * size;
    }

    public String getSortField() {
        return sortField;
    }

    public void setSortField(String sortField) {
        this.sortField = sortField;
    }
}
