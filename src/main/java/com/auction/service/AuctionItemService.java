package com.auction.service;

import com.auction.dto.ItemDTO;
import com.auction.entity.AuctionItem;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.List;

public interface AuctionItemService {
    void addItem(ItemDTO dto, Long sellerId);

    AuctionItem getItemDetail(Long id);

    IPage<AuctionItem> searchItems(String keyword, Long categoryId, Integer page, Integer size);

    IPage<AuctionItem> getMyItems(Long sellerId, Integer status, Integer page, Integer size);

    void updateItem(Long id, ItemDTO dto, Long userId);

    void cancelItem(Long id, Long userId);

    void deleteItem(Long id, Long userId);

    void relaunchItem(Long id, Long userId);

    void endAuction(Long id, Long userId);

    List<AuctionItem> getHotItems(int limit);
}
