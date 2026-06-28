package com.auction.service.impl;

import com.auction.entity.*;
import com.auction.mapper.*;
import com.auction.service.OrderService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private AuctionItemMapper itemMapper;
    @Autowired
    private NotificationMapper notificationMapper;

    @Override
    @Transactional
    public void createOrder(Long itemId) {
        AuctionItem item = itemMapper.selectById(itemId);
        if (item == null || item.getWinnerId() == null) throw new RuntimeException("无法创建订单");

        // 检查是否已存在订单
        Long count = orderMapper.selectCount(
                new LambdaQueryWrapper<AuctionOrder>().eq(AuctionOrder::getItemId, itemId));
        if (count > 0) throw new RuntimeException("订单已存在");

        AuctionOrder order = new AuctionOrder();
        order.setItemId(item.getId());
        order.setBuyerId(item.getWinnerId());
        order.setSellerId(item.getSellerId());
        order.setFinalPrice(item.getCurrentPrice());
        order.setStatus(0);
        orderMapper.insert(order);

        // 通知买家
        Notification n = new Notification();
        n.setUserId(item.getWinnerId());
        n.setTitle("恭喜中标！");
        n.setContent("您已成功拍得「" + item.getTitle() + "」，成交价 ¥" + item.getCurrentPrice() + "，请尽快付款");
        n.setType(2);
        n.setIsRead(0);
        notificationMapper.insert(n);
    }

    @Override
    public IPage<AuctionOrder> getMyBuyOrders(Long buyerId, Integer status, Integer page, Integer size) {
        List<AuctionOrder> all = orderMapper.selectBuyOrdersWithItemTitle(buyerId);
        if (status != null) {
            all = all.stream().filter(o -> o.getStatus().equals(status)).collect(Collectors.toList());
        }
        int start = (page - 1) * size;
        int end = Math.min(start + size, all.size());
        List<AuctionOrder> pageData = start < all.size() ? all.subList(start, end) : Collections.emptyList();
        Page<AuctionOrder> result = new Page<>(page, size, all.size());
        result.setRecords(pageData);
        return result;
    }

    @Override
    public IPage<AuctionOrder> getMySellOrders(Long sellerId, Integer status, Integer page, Integer size) {
        List<AuctionOrder> all = orderMapper.selectSellOrdersWithItemTitle(sellerId);
        if (status != null) {
            all = all.stream().filter(o -> o.getStatus().equals(status)).collect(Collectors.toList());
        }
        int start = (page - 1) * size;
        int end = Math.min(start + size, all.size());
        List<AuctionOrder> pageData = start < all.size() ? all.subList(start, end) : List.of();
        Page<AuctionOrder> result = new Page<>(page, size, all.size());
        result.setRecords(pageData);
        return result;
    }

    @Override
    @Transactional
    public void payOrder(Long orderId, Long userId) {
        AuctionOrder order = orderMapper.selectById(orderId);
        if (order == null) throw new RuntimeException("订单不存在");
        if (!order.getBuyerId().equals(userId)) throw new RuntimeException("无权操作");
        if (order.getStatus() != 0) throw new RuntimeException("订单状态异常");
        order.setStatus(1);
        order.setPayTime(LocalDateTime.now());
        orderMapper.updateById(order);
    }

    @Override
    @Transactional
    public void shipOrder(Long orderId, Long userId, String address) {
        AuctionOrder order = orderMapper.selectById(orderId);
        if (order == null) throw new RuntimeException("订单不存在");
        if (!order.getSellerId().equals(userId)) throw new RuntimeException("无权操作");
        if (order.getStatus() != 1) throw new RuntimeException("订单状态异常");
        order.setStatus(2);
        order.setShipTime(LocalDateTime.now());
        order.setAddress(address);
        orderMapper.updateById(order);
    }

    @Override
    @Transactional
    public void confirmReceive(Long orderId, Long userId) {
        AuctionOrder order = orderMapper.selectById(orderId);
        if (order == null) throw new RuntimeException("订单不存在");
        if (!order.getBuyerId().equals(userId)) throw new RuntimeException("无权操作");
        if (order.getStatus() != 2) throw new RuntimeException("订单状态异常");
        order.setStatus(3);
        order.setReceiveTime(LocalDateTime.now());
        orderMapper.updateById(order);
    }
}
