package com.auction.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("auction_order")
public class AuctionOrder {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long itemId;
    private Long buyerId;
    private Long sellerId;
    private BigDecimal finalPrice;
    private Integer status; // 0-待付款 1-已付款 2-已发货 3-已完成 4-已取消
    private LocalDateTime payTime;
    private LocalDateTime shipTime;
    private LocalDateTime receiveTime;
    private String address;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    @TableField(exist = false)
    private String itemTitle;
    @TableField(exist = false)
    private String buyerName;
    @TableField(exist = false)
    private String sellerName;
}
