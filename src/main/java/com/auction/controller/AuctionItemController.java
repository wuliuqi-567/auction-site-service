package com.auction.controller;

import com.auction.dto.ItemDTO;
import com.auction.entity.AuctionItem;
import com.auction.service.AuctionItemService;
import com.auction.util.Result;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/item")
@Api(tags = "拍卖品模块")
public class AuctionItemController {

    @Autowired
    private AuctionItemService itemService;

    @PostMapping("/add")
    @ApiOperation("发布拍卖品")
    public Result<?> addItem(@Valid @RequestBody ItemDTO dto, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        itemService.addItem(dto, userId);
        return Result.success();
    }

    @GetMapping("/detail/{id}")
    @ApiOperation("获取拍卖品详情")
    public Result<?> getDetail(@PathVariable Long id) {
        AuctionItem item = itemService.getItemDetail(id);
        return Result.success(item);
    }

    @GetMapping("/search")
    @ApiOperation("搜索拍卖品")
    public Result<?> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        IPage<AuctionItem> result = itemService.searchItems(keyword, categoryId, page, size);
        return Result.success(result);
    }

    @GetMapping("/list")
    @ApiOperation("获取拍卖品列表（进行中）")
    public Result<?> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        IPage<AuctionItem> result = itemService.searchItems(keyword, categoryId, page, size);
        return Result.success(result);
    }

    @GetMapping("/my")
    @ApiOperation("获取我的拍卖品")
    public Result<?> myItems(
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        IPage<AuctionItem> result = itemService.getMyItems(userId, status, page, size);
        return Result.success(result);
    }

    @PutMapping("/update/{id}")
    @ApiOperation("更新拍卖品")
    public Result<?> update(@PathVariable Long id, @Valid @RequestBody ItemDTO dto, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        itemService.updateItem(id, dto, userId);
        return Result.success();
    }

    @PutMapping("/cancel/{id}")
    @ApiOperation("取消拍卖")
    public Result<?> cancel(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        itemService.cancelItem(id, userId);
        return Result.success();
    }

    @PutMapping("/end/{id}")
    @ApiOperation("手动结束竞价")
    public Result<?> endAuction(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        itemService.endAuction(id, userId);
        return Result.success();
    }

    @PutMapping("/relaunch/{id}")
    @ApiOperation("重新上架拍卖品")
    public Result<?> relaunch(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        itemService.relaunchItem(id, userId);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    @ApiOperation("删除拍卖品（仅未开始/已下架）")
    public Result<?> delete(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        itemService.deleteItem(id, userId);
        return Result.success();
    }

    @GetMapping("/hot")
    @ApiOperation("获取热门拍卖品")
    public Result<?> hot(@RequestParam(defaultValue = "6") int limit) {
        List<AuctionItem> items = itemService.getHotItems(limit);
        return Result.success(items);
    }
}
