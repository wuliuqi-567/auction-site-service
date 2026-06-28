package com.auction.mapper;

import com.auction.entity.Bid;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface BidMapper extends BaseMapper<Bid> {

    @Select("SELECT bidder_id FROM bid WHERE item_id = #{itemId} ORDER BY amount DESC LIMIT 1")
    Long findHighestBidder(@Param("itemId") Long itemId);

    @Select("SELECT b.id, b.item_id, b.bidder_id, b.amount, b.create_time, u.nickname AS bidder_name FROM bid b LEFT JOIN `user` u ON b.bidder_id = u.id WHERE b.item_id = #{itemId} ORDER BY b.amount DESC")
    List<Bid> selectBidsWithBidderName(@Param("itemId") Long itemId);

    @Select("SELECT b.id, b.item_id, b.bidder_id, b.amount, b.create_time, a.title AS item_title FROM bid b LEFT JOIN auction_item a ON b.item_id = a.id WHERE b.bidder_id = #{bidderId} ORDER BY b.create_time DESC")
    List<Bid> selectMyBidsWithItemTitle(@Param("bidderId") Long bidderId);
}
