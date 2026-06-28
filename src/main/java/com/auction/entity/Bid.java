package com.auction.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("bid")
public class Bid {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long itemId;
    private Long bidderId;
    private BigDecimal amount;
    private LocalDateTime createTime;

    @TableField(exist = false)
    private String bidderName;
    @TableField(exist = false)
    private String itemTitle;
}
