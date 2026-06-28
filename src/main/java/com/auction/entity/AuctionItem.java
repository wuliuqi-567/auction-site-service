package com.auction.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("auction_item")
public class AuctionItem {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private String description;
    private String images;
    private Long categoryId;
    private Long sellerId;
    private BigDecimal startPrice;
    private BigDecimal currentPrice;
    private BigDecimal reservePrice;
    private BigDecimal bidIncrement;
    private BigDecimal deposit;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer status; // 0-未开始 1-进行中 2-已结束 3-已取消
    private Long winnerId;
    private Integer viewCount;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    // 非数据库字段
    @TableField(exist = false)
    private String categoryName;
    @TableField(exist = false)
    private String sellerName;
    @TableField(exist = false)
    private String winnerName;
    @TableField(exist = false)
    private Integer bidCount;
}
