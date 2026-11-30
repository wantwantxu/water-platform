package com.bixww.auth.sys.dto;

import com.alibaba.excel.annotation.ExcelProperty;

public class SysOfficeDto {

  @ExcelProperty(value = "id",index = 0)
  private String id;

  @ExcelProperty(value = "名称",index = 1)
  private String name;




  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }


  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }
}
