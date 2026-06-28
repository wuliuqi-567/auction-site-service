package com.auction.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("notification")
public class Notification {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String title;
    private String content;
    private Integer type; // 0-系统通知 1-出价通知 2-中标通知
    private Integer isRead; // 0-未读 1-已读
    private LocalDateTime createTime;
}
