package com.auction.service.impl;

import com.auction.dto.BidDTO;
import com.auction.entity.AuctionItem;
import com.auction.entity.Bid;
import com.auction.entity.Notification;
import com.auction.mapper.AuctionItemMapper;
import com.auction.mapper.BidMapper;
import com.auction.mapper.NotificationMapper;
import com.auction.service.BidService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class BidServiceImpl implements BidService {

    @Autowired
    private BidMapper bidMapper;
    @Autowired
    private AuctionItemMapper itemMapper;
    @Autowired
    private NotificationMapper notificationMapper;

    @Override
    @Transactional
    public void placeBid(BidDTO dto, Long bidderId) {
        AuctionItem item = itemMapper.selectById(dto.getItemId());
        if (item == null) throw new RuntimeException("拍卖品不存在");
        if (item.getStatus() != 1) throw new RuntimeException("拍卖未在进行中");
        if (item.getSellerId().equals(bidderId)) throw new RuntimeException("不能竞拍自己发布的商品");

        BigDecimal currentPrice = item.getCurrentPrice();
        BigDecimal minBid = currentPrice.compareTo(BigDecimal.ZERO) == 0
                ? item.getStartPrice()
                : currentPrice.add(item.getBidIncrement());

        if (dto.getAmount().compareTo(minBid) < 0) {
            throw new RuntimeException("出价不得低于 " + minBid);
        }

        // 先查前最高出价者（在插入新bid之前）
        Long previousBidder = bidMapper.findHighestBidder(item.getId());

        // 保存出价记录
        Bid bid = new Bid();
        bid.setItemId(dto.getItemId());
        bid.setBidderId(bidderId);
        bid.setAmount(dto.getAmount());
        bidMapper.insert(bid);

        // 更新当前最高价
        item.setCurrentPrice(dto.getAmount());
        itemMapper.updateById(item);

        // 通知被超越的前最高出价者
        if (previousBidder != null && !previousBidder.equals(bidderId)) {
            Notification n = new Notification();
            n.setUserId(previousBidder);
            n.setTitle("您的出价已被超越");
            n.setContent("您在「" + item.getTitle() + "」的出价已被超越，当前最高价 ¥" + dto.getAmount());
            n.setType(1);
            n.setIsRead(0);
            notificationMapper.insert(n);
        }
    }

    @Override
    public IPage<Bid> getItemBids(Long itemId, Integer page, Integer size) {
        // 使用自定义查询关联用户表获取出价者昵称
        List<Bid> allBids = bidMapper.selectBidsWithBidderName(itemId);
        // 手动分页
        int start = (page - 1) * size;
        int end = Math.min(start + size, allBids.size());
        List<Bid> pageData = start < allBids.size() ? allBids.subList(start, end) : java.util.Collections.emptyList();
        Page<Bid> result = new Page<>(page, size, allBids.size());
        result.setRecords(pageData);
        return result;
    }

    @Override
    public List<Bid> getMyBids(Long bidderId) {
        return bidMapper.selectMyBidsWithItemTitle(bidderId);
    }
}
