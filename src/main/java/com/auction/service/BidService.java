package com.auction.service;

import com.auction.dto.BidDTO;
import com.auction.entity.Bid;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.List;

public interface BidService {
    void placeBid(BidDTO dto, Long bidderId);
    IPage<Bid> getItemBids(Long itemId, Integer page, Integer size);
    List<Bid> getMyBids(Long bidderId);
}
