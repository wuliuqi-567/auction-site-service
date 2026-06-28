package com.auction.controller;

import com.auction.entity.AuctionOrder;
import com.auction.service.OrderService;
import com.auction.util.Result;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/order")
@Api(tags = "订单模块")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @PostMapping("/create/{itemId}")
    @ApiOperation("创建订单（拍卖结束后）")
    public Result<?> createOrder(@PathVariable Long itemId) {
        orderService.createOrder(itemId);
        return Result.success();
    }

    @GetMapping("/buy")
    @ApiOperation("我的买入订单")
    public Result<?> buyOrders(
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        IPage<AuctionOrder> result = orderService.getMyBuyOrders(userId, status, page, size);
        return Result.success(result);
    }

    @GetMapping("/sell")
    @ApiOperation("我的卖出订单")
    public Result<?> sellOrders(
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        IPage<AuctionOrder> result = orderService.getMySellOrders(userId, status, page, size);
        return Result.success(result);
    }

    @PutMapping("/pay/{id}")
    @ApiOperation("付款")
    public Result<?> pay(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        orderService.payOrder(id, userId);
        return Result.success();
    }

    @PutMapping("/ship/{id}")
    @ApiOperation("发货")
    public Result<?> ship(@PathVariable Long id, @RequestParam String address, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        orderService.shipOrder(id, userId, address);
        return Result.success();
    }

    @PutMapping("/confirm/{id}")
    @ApiOperation("确认收货")
    public Result<?> confirm(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        orderService.confirmReceive(id, userId);
        return Result.success();
    }
}
