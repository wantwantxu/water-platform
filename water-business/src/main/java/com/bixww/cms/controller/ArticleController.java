package com.bixww.cms.controller;

import com.bixww.cms.dto.Article;
import com.bixww.cms.dto.ArticleList;
import com.bixww.cms.model.SsArticle;
import com.bixww.cms.query.ArticleQuery;
import com.bixww.cms.service.ArticleService;
import com.bixww.common.vo.CommonResult;
import com.bixww.xcommon.vo.IPage;
import com.bixww.xcommon.vo.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;

@RestController
@Validated
@Api(tags = "article", description = "新闻管理")
@RequestMapping(value = "/wxadmin/article")
public class ArticleController {
    @Autowired
    private ArticleService articleService;

    @ApiOperation("文章列表")
    @GetMapping(value = "/list")
    public CommonResult<IPage<ArticleList>> list(Page<SsArticle> page, ArticleQuery query) {
        IPage<ArticleList> list = articleService.list(page, query);
        return CommonResult.success(list);
    }

    @ApiOperation("文章详情")
    @GetMapping(value = "/get")
    public CommonResult<Article> get(@ApiParam(name = "id") @RequestParam @NotEmpty(message = "不可为空") String id) {
        Article article = articleService.get(id);
        return CommonResult.success(article);
    }

    @ApiOperation("文章新增")
    @PostMapping("/save")
    public CommonResult<Integer> save(@Valid @RequestBody Article article){
        int count = articleService.insertArticle(article);
        return CommonResult.success(count);
    }

    @ApiOperation("文章删除")
    @PostMapping("/delete")
    public CommonResult<Integer> delete(@Valid ArticleQuery query){
        int count = articleService.delete(query);
        return CommonResult.success(count);
    }

    @ApiOperation("文章修改")
    @PostMapping("/update")
    public CommonResult<Integer> update(@Valid @RequestBody Article article){
        int count = articleService.update(article);
        return CommonResult.success(count);
    }

    @ApiOperation("查询文章数据")
    @PostMapping("/queryArticleData")
    public CommonResult<String> queryArticleData(@RequestBody Article article){
        String count = articleService.queryArticleData(article);
        return CommonResult.success(count);
    }
}
