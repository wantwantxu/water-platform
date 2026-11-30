package com.bixww.cms.model;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("文章附件")
@TableName("ss_article_files")
public class SsArticleFiles {

    @ApiModelProperty("主键")
    @TableId
    private String id;

    @ApiModelProperty("附件标题")
    private String title;

    @ApiModelProperty("文件路径")
    private String filePath;

    @ApiModelProperty("创建时间")
    private String createTime;

    @ApiModelProperty("文件类型（后缀，如 .pdf）")
    private String type;

    @ApiModelProperty("关联文章ID")
    private String articleId;
}
