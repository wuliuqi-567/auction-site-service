package com.auction.mapper;

import com.auction.entity.AuctionItem;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.*;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface AuctionItemMapper extends BaseMapper<AuctionItem> {

    @Select("SELECT ai.*, c.name as category_name, u.nickname as seller_name, " +
            "(SELECT COUNT(*) FROM bid b WHERE b.item_id = ai.id) as bid_count " +
            "FROM auction_item ai " +
            "LEFT JOIN category c ON ai.category_id = c.id " +
            "LEFT JOIN `user` u ON ai.seller_id = u.id " +
            "WHERE ai.status = #{status} AND ai.end_time <= #{time} " +
            "ORDER BY ai.end_time ASC")
    List<AuctionItem> selectByStatusAndEndTime(@Param("status") Integer status, @Param("time") LocalDateTime time);

    @Select("SELECT ai.*, c.name as category_name, u.nickname as seller_name " +
            "FROM auction_item ai " +
            "LEFT JOIN category c ON ai.category_id = c.id " +
            "LEFT JOIN `user` u ON ai.seller_id = u.id " +
            "WHERE ai.status = #{status} AND ai.start_time <= #{time} " +
            "ORDER BY ai.start_time ASC")
    List<AuctionItem> selectByStatusAndStartTime(@Param("status") Integer status, @Param("time") LocalDateTime time);

    @Select("<script>" +
            "SELECT ai.*, c.name as category_name, u.nickname as seller_name, " +
            "(SELECT COUNT(*) FROM bid b WHERE b.item_id = ai.id) as bid_count " +
            "FROM auction_item ai " +
            "LEFT JOIN category c ON ai.category_id = c.id " +
            "LEFT JOIN `user` u ON ai.seller_id = u.id " +
            "WHERE ai.status = 1" +
            "<if test='keyword != null and keyword != \"\"'> AND (ai.title LIKE CONCAT('%',#{keyword},'%') OR ai.description LIKE CONCAT('%',#{keyword},'%'))</if>" +
            "<if test='categoryId != null'> AND ai.category_id = #{categoryId}</if>" +
            " ORDER BY ai.end_time ASC" +
            "</script>")
    IPage<AuctionItem> searchItems(Page<AuctionItem> page,
                                   @Param("keyword") String keyword,
                                   @Param("categoryId") Long categoryId);

    @Select("SELECT ai.*, c.name as category_name, u.nickname as seller_name, " +
            "wu.nickname as winner_name, " +
            "(SELECT COUNT(*) FROM bid b WHERE b.item_id = ai.id) as bid_count " +
            "FROM auction_item ai " +
            "LEFT JOIN category c ON ai.category_id = c.id " +
            "LEFT JOIN `user` u ON ai.seller_id = u.id " +
            "LEFT JOIN `user` wu ON ai.winner_id = wu.id " +
            "WHERE ai.id = #{id}")
    AuctionItem selectItemDetail(@Param("id") Long id);
}
