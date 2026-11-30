package com.bixww.cms.model;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("文章栏目")
@TableName("ss_category")
public class Category {

    @ApiModelProperty("主键")
    @TableId
    private String id;

    @ApiModelProperty("栏目名称")
    private String categoryName;
}
