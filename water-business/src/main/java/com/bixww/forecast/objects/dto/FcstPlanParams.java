package com.bixww.forecast.objects.dto;


import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "预报方案参数DTO")
public class FcstPlanParams{
   /** 模型参数名称 */
   @Schema(description ="模型参数名称", name = "模型参数名称")
   private String paramsName ;

   /** 模型参数值 */
   @Schema(description ="模型参数值", name = "模型参数值")
   private String paramsValue ;

   /** 参数类别 */
   @Schema(description ="参数类别", name = "参数类别")
   private String paramsCategory;
   /** 备注 */
   @Schema(description ="备注", name = "备注")
   private String comments ;

   public String getParamsName() {
      return paramsName;
   }

   public void setParamsName(String paramsName) {
      this.paramsName = paramsName;
   }

   public String getParamsValue() {
      return paramsValue;
   }

   public void setParamsValue(String paramsValue) {
      this.paramsValue = paramsValue;
   }

   public String getParamsCategory() {
      return paramsCategory;
   }

   public void setParamsCategory(String paramsCategory) {
      this.paramsCategory = paramsCategory;
   }

   public String getComments() {
      return comments;
   }

   public void setComments(String comments) {
      this.comments = comments;
   }
}
