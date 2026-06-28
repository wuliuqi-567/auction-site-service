package com.auction.controller;

import com.auction.entity.Category;
import com.auction.service.CategoryService;
import com.auction.util.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/category")
@Api(tags = "分类模块")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    @GetMapping("/list")
    @ApiOperation("获取所有分类")
    public Result<?> list() {
        List<Category> categories = categoryService.listAll();
        return Result.success(categories);
    }
}
