package com.auction.mapper;

import com.auction.entity.AuctionOrder;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface OrderMapper extends BaseMapper<AuctionOrder> {

    @Select("SELECT o.*, a.title AS item_title FROM auction_order o LEFT JOIN auction_item a ON o.item_id = a.id WHERE o.buyer_id = #{buyerId} ORDER BY o.create_time DESC")
    List<AuctionOrder> selectBuyOrdersWithItemTitle(@Param("buyerId") Long buyerId);

    @Select("SELECT o.*, a.title AS item_title FROM auction_order o LEFT JOIN auction_item a ON o.item_id = a.id WHERE o.seller_id = #{sellerId} ORDER BY o.create_time DESC")
    List<AuctionOrder> selectSellOrdersWithItemTitle(@Param("sellerId") Long sellerId);
}
