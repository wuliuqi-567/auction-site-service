package com.auction.config;

import com.auction.entity.AuctionItem;
import com.auction.entity.AuctionOrder;
import com.auction.entity.Notification;
import com.auction.mapper.AuctionItemMapper;
import com.auction.mapper.BidMapper;
import com.auction.mapper.NotificationMapper;
import com.auction.mapper.OrderMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Component
public class AuctionScheduler {

    @Autowired
    private AuctionItemMapper itemMapper;
    @Autowired
    private BidMapper bidMapper;
    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private NotificationMapper notificationMapper;

    /**
     * 每分钟检查：将到期的拍卖品状态设为"已结束"，并确定中标者，自动生成订单
     */
    @Scheduled(fixedRate = 60000)
    @Transactional
    public void checkExpiredAuctions() {
        List<AuctionItem> items = itemMapper.selectByStatusAndEndTime(1, LocalDateTime.now());
        for (AuctionItem item : items) {
            // 如果有出价且达到保留价，确定中标者并生成订单（状态4=已卖出）
            if (item.getCurrentPrice().compareTo(BigDecimal.ZERO) > 0
                    && (item.getReservePrice() == null
                        || item.getReservePrice().compareTo(BigDecimal.ZERO) <= 0
                        || item.getCurrentPrice().compareTo(item.getReservePrice()) >= 0)) {
                Long winnerId = bidMapper.findHighestBidder(item.getId());
                item.setWinnerId(winnerId);
                item.setStatus(4); // 已卖出
                itemMapper.updateById(item);
                createOrderForWinner(item, winnerId);
            } else {
                item.setStatus(2); // 已结束（无人出价或未达保留价）
                itemMapper.updateById(item);
            }
        }
    }

    private void createOrderForWinner(AuctionItem item, Long winnerId) {
        Long count = orderMapper.selectCount(
                new LambdaQueryWrapper<AuctionOrder>().eq(AuctionOrder::getItemId, item.getId()));
        if (count > 0) return;
        AuctionOrder order = new AuctionOrder();
        order.setItemId(item.getId());
        order.setBuyerId(winnerId);
        order.setSellerId(item.getSellerId());
        order.setFinalPrice(item.getCurrentPrice());
        order.setStatus(0);
        orderMapper.insert(order);
        Notification n = new Notification();
        n.setUserId(winnerId);
        n.setTitle("恭喜中标！");
        n.setContent("您已成功拍得「" + item.getTitle() + "」，成交价 ¥" + item.getCurrentPrice() + "，请尽快付款");
        n.setType(2);
        n.setIsRead(0);
        notificationMapper.insert(n);
    }

    /**
     * 每分钟检查：将到达开始时间的拍卖品状态设为"进行中"
     */
    @Scheduled(fixedRate = 60000)
    public void checkStartingAuctions() {
        List<AuctionItem> items = itemMapper.selectByStatusAndStartTime(0, LocalDateTime.now());
        for (AuctionItem item : items) {
            item.setStatus(1); // 进行中
            itemMapper.updateById(item);
        }
    }
}
