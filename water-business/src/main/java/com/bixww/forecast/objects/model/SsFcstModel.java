package com.bixww.forecast.objects.model;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

/**
* 预报模型表;
*/
@Schema(description = "预报模型表")
@TableName("SS_FCST_MODEL")
public class SsFcstModel implements Serializable,Cloneable{
   @TableId
   @Schema(description ="ID")
   private Integer id ;
   @Schema(description ="模型名称")
   private String name ;

   public Integer getId() {
      return id;
   }

   public void setId(Integer id) {
      this.id = id;
   }

   public String getName() {
      return name;
   }

   public void setName(String name) {
      this.name = name;
   }
}