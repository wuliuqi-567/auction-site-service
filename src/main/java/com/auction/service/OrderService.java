package com.auction.service;

import com.auction.entity.AuctionOrder;
import com.baomidou.mybatisplus.core.metadata.IPage;

public interface OrderService {
    void createOrder(Long itemId);
    IPage<AuctionOrder> getMyBuyOrders(Long buyerId, Integer status, Integer page, Integer size);
    IPage<AuctionOrder> getMySellOrders(Long sellerId, Integer status, Integer page, Integer size);
    void payOrder(Long orderId, Long userId);
    void shipOrder(Long orderId, Long userId, String address);
    void confirmReceive(Long orderId, Long userId);
}
