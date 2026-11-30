package com.bixww.cms.controller;

import com.bixww.cms.model.Category;
import com.bixww.cms.service.CategoryService;
import com.bixww.common.vo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Api(tags = "category", description = "文章栏目")
@RequestMapping(value = "/wxadmin/category")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    @ApiOperation("全部栏目")
    @GetMapping("/listAll")
    public CommonResult<List<Category>> listAll() {
        List<Category> list = categoryService.listAll();
        return CommonResult.success(list);
    }
}
