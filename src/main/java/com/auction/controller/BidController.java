package com.auction.controller;

import com.auction.dto.BidDTO;
import com.auction.entity.Bid;
import com.auction.service.BidService;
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
@RequestMapping("/bid")
@Api(tags = "出价模块")
public class BidController {

    @Autowired
    private BidService bidService;

    @PostMapping("/place")
    @ApiOperation("出价")
    public Result<?> placeBid(@Valid @RequestBody BidDTO dto, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        bidService.placeBid(dto, userId);
        return Result.success();
    }

    @GetMapping("/item/{itemId}")
    @ApiOperation("获取拍卖品出价记录")
    public Result<?> getItemBids(
            @PathVariable Long itemId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        IPage<Bid> result = bidService.getItemBids(itemId, page, size);
        return Result.success(result);
    }

    @GetMapping("/my")
    @ApiOperation("获取我的出价记录")
    public Result<?> myBids(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<Bid> bids = bidService.getMyBids(userId);
        return Result.success(bids);
    }
}
