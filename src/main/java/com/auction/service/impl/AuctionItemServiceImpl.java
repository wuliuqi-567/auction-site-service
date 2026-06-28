package com.auction.service.impl;

import com.auction.dto.ItemDTO;
import com.auction.entity.AuctionItem;
import com.auction.entity.AuctionOrder;
import com.auction.entity.Notification;
import com.auction.mapper.AuctionItemMapper;
import com.auction.mapper.BidMapper;
import com.auction.mapper.NotificationMapper;
import com.auction.mapper.OrderMapper;
import com.auction.service.AuctionItemService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AuctionItemServiceImpl implements AuctionItemService {

    @Autowired
    private AuctionItemMapper itemMapper;

    @Resource
    private BidMapper bidMapper;
    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private NotificationMapper notificationMapper;

    @Override
    public void addItem(ItemDTO dto, Long sellerId) {
        if (dto.getEndTime().isBefore(dto.getStartTime())) {
            throw new RuntimeException("结束时间必须晚于开始时间");
        }
        AuctionItem item = new AuctionItem();
        item.setTitle(dto.getTitle());
        item.setDescription(dto.getDescription());
        item.setImages(dto.getImages());
        item.setCategoryId(dto.getCategoryId());
        item.setSellerId(sellerId);
        item.setStartPrice(dto.getStartPrice());
        item.setCurrentPrice(BigDecimal.ZERO);
        item.setReservePrice(dto.getReservePrice() != null ? dto.getReservePrice() : BigDecimal.ZERO);
        item.setBidIncrement(dto.getBidIncrement() != null ? dto.getBidIncrement() : new BigDecimal("1.00"));
        item.setDeposit(dto.getDeposit() != null ? dto.getDeposit() : BigDecimal.ZERO);
        item.setStartTime(dto.getStartTime());
        item.setEndTime(dto.getEndTime());
        // 开始时间已到或已过 → 进行中，否则 → 未开始（与定时任务逻辑一致）
        item.setStatus(!dto.getStartTime().isAfter(LocalDateTime.now()) ? 1 : 0);
        item.setViewCount(0);
        itemMapper.insert(item);
    }

    @Override
    public AuctionItem getItemDetail(Long id) {
        AuctionItem item = itemMapper.selectItemDetail(id);
        if (item == null) throw new RuntimeException("拍卖品不存在");
        // 增加浏览量
        item.setViewCount(item.getViewCount() + 1);
        itemMapper.updateById(item);
        return item;
    }

    @Override
    public IPage<AuctionItem> searchItems(String keyword, Long categoryId, Integer page, Integer size) {
        return itemMapper.searchItems(new Page<>(page, size), keyword, categoryId);
    }

    @Override
    public IPage<AuctionItem> getMyItems(Long sellerId, Integer status, Integer page, Integer size) {
        LambdaQueryWrapper<AuctionItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AuctionItem::getSellerId, sellerId);
        if (status != null) wrapper.eq(AuctionItem::getStatus, status);
        wrapper.orderByDesc(AuctionItem::getCreateTime);
        return itemMapper.selectPage(new Page<>(page, size), wrapper);
    }

    @Override
    public void updateItem(Long id, ItemDTO dto, Long userId) {
        AuctionItem item = itemMapper.selectById(id);
        if (item == null) throw new RuntimeException("拍卖品不存在");
        if (!item.getSellerId().equals(userId)) throw new RuntimeException("无权修改");
        if (item.getStatus() != 0 && item.getStatus() != 3) throw new RuntimeException("只有未开始或已下架的商品可以修改");
        item.setTitle(dto.getTitle());
        item.setDescription(dto.getDescription());
        item.setImages(dto.getImages());
        item.setCategoryId(dto.getCategoryId());
        item.setStartPrice(dto.getStartPrice());
        item.setReservePrice(dto.getReservePrice() != null ? dto.getReservePrice() : BigDecimal.ZERO);
        item.setBidIncrement(dto.getBidIncrement() != null ? dto.getBidIncrement() : new BigDecimal("1.00"));
        item.setStartTime(dto.getStartTime());
        item.setEndTime(dto.getEndTime());
        itemMapper.updateById(item);
    }

    @Override
    public void cancelItem(Long id, Long userId) {
        AuctionItem item = itemMapper.selectById(id);
        if (item == null) throw new RuntimeException("拍卖品不存在");
        if (!item.getSellerId().equals(userId)) throw new RuntimeException("无权操作");
        if (item.getStatus() == 2 || item.getStatus() == 4) throw new RuntimeException("拍卖已结束或已卖出，无法下架");
        item.setStatus(3);
        itemMapper.updateById(item);
    }

    @Override
    public void deleteItem(Long id, Long userId) {
        AuctionItem item = itemMapper.selectById(id);
        if (item == null) throw new RuntimeException("拍卖品不存在");
        if (!item.getSellerId().equals(userId)) throw new RuntimeException("无权删除");
        if (item.getStatus() != 0 && item.getStatus() != 2 && item.getStatus() != 3) throw new RuntimeException("只有未开始、已结束或已下架的商品可以删除");
        itemMapper.deleteById(id);
    }

    @Override
    public void relaunchItem(Long id, Long userId) {
        AuctionItem item = itemMapper.selectById(id);
        if (item == null) throw new RuntimeException("拍卖品不存在");
        if (!item.getSellerId().equals(userId)) throw new RuntimeException("无权操作");
        if (item.getStatus() != 2 && item.getStatus() != 3) throw new RuntimeException("只有已结束或已下架的商品可以重新上架");
        // 重置状态为未开始，清空出价相关数据
        item.setStatus(0);
        item.setCurrentPrice(BigDecimal.ZERO);
        item.setWinnerId(null);
        itemMapper.updateById(item);
    }

    @Override
    @Transactional
    public void endAuction(Long id, Long userId) {
        AuctionItem item = itemMapper.selectById(id);
        if (item == null) throw new RuntimeException("拍卖品不存在");
        if (!item.getSellerId().equals(userId)) throw new RuntimeException("无权操作");
        if (item.getStatus() != 1) throw new RuntimeException("只有拍卖中的商品可以结束竞价");
        // 如果有出价且达到保留价，确定中标者并自动生成订单（状态4=已卖出）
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

    private void createOrderForWinner(AuctionItem item, Long winnerId) {
        // 检查订单是否已存在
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
        // 通知买家中标
        Notification n = new Notification();
        n.setUserId(winnerId);
        n.setTitle("恭喜中标！");
        n.setContent("您已成功拍得「" + item.getTitle() + "」，成交价 ¥" + item.getCurrentPrice() + "，请尽快付款");
        n.setType(2);
        n.setIsRead(0);
        notificationMapper.insert(n);
    }

    @Override
    public List<AuctionItem> getHotItems(int limit) {
        return itemMapper.selectPage(new Page<>(1, limit),
                new LambdaQueryWrapper<AuctionItem>()
                        .eq(AuctionItem::getStatus, 1)
                        .orderByDesc(AuctionItem::getViewCount))
                .getRecords();
    }
}
