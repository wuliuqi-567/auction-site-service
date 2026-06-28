-- 拍卖网站数据库初始化脚本 (MySQL版本)

-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `username` VARCHAR(50) NOT NULL UNIQUE,
  `password` VARCHAR(255) NOT NULL,
  `nickname` VARCHAR(100) DEFAULT '',
  `email` VARCHAR(100) DEFAULT '',
  `phone` VARCHAR(20) DEFAULT '',
  `avatar` VARCHAR(500) DEFAULT '',
  `balance` DECIMAL(12,2) DEFAULT 0.00,
  `role` TINYINT DEFAULT 0 COMMENT '0-普通用户 1-管理员',
  `status` TINYINT DEFAULT 1 COMMENT '0-禁用 1-正常',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 拍卖品分类表
CREATE TABLE IF NOT EXISTS `category` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `name` VARCHAR(100) NOT NULL,
  `description` VARCHAR(500) DEFAULT '',
  `sort_order` INT DEFAULT 0,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 拍卖品表
CREATE TABLE IF NOT EXISTS `auction_item` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `title` VARCHAR(200) NOT NULL,
  `description` TEXT,
  `images` VARCHAR(2000) DEFAULT '' COMMENT '图片URL逗号分隔',
  `category_id` BIGINT,
  `seller_id` BIGINT NOT NULL COMMENT '卖家ID',
  `start_price` DECIMAL(12,2) NOT NULL COMMENT '起拍价',
  `current_price` DECIMAL(12,2) DEFAULT 0.00 COMMENT '当前最高价',
  `reserve_price` DECIMAL(12,2) DEFAULT 0.00 COMMENT '保留价/底价',
  `bid_increment` DECIMAL(10,2) DEFAULT 1.00 COMMENT '加价幅度',
  `deposit` DECIMAL(12,2) DEFAULT 0.00 COMMENT '保证金',
  `start_time` DATETIME NOT NULL COMMENT '开始时间',
  `end_time` DATETIME NOT NULL COMMENT '结束时间',
  `status` TINYINT DEFAULT 0 COMMENT '0-未开始 1-拍卖中 2-已结束 3-已下架 4-已卖出',
  `winner_id` BIGINT DEFAULT NULL COMMENT '中标者ID',
  `view_count` INT DEFAULT 0,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 出价记录表
CREATE TABLE IF NOT EXISTS `bid` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `item_id` BIGINT NOT NULL,
  `bidder_id` BIGINT NOT NULL,
  `amount` DECIMAL(12,2) NOT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 竞拍记录/订单表
CREATE TABLE IF NOT EXISTS `auction_order` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `item_id` BIGINT NOT NULL,
  `buyer_id` BIGINT NOT NULL COMMENT '买家ID',
  `seller_id` BIGINT NOT NULL COMMENT '卖家ID',
  `final_price` DECIMAL(12,2) NOT NULL,
  `status` TINYINT DEFAULT 0 COMMENT '0-待付款 1-已付款 2-已发货 3-已完成 4-已取消',
  `pay_time` DATETIME DEFAULT NULL,
  `ship_time` DATETIME DEFAULT NULL,
  `receive_time` DATETIME DEFAULT NULL,
  `address` VARCHAR(500) DEFAULT '',
  `remark` VARCHAR(500) DEFAULT '',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 消息通知表
CREATE TABLE IF NOT EXISTS `notification` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `user_id` BIGINT NOT NULL,
  `title` VARCHAR(200) NOT NULL,
  `content` TEXT,
  `type` TINYINT DEFAULT 0 COMMENT '0-系统通知 1-出价通知 2-中标通知',
  `is_read` TINYINT DEFAULT 0 COMMENT '0-未读 1-已读',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 初始化管理员 (密码: admin123)
INSERT IGNORE INTO `user` (`username`, `password`, `nickname`, `role`, `status`)
VALUES ('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '管理员', 1, 1);

-- 初始化分类
INSERT IGNORE INTO `category` (`id`, `name`, `description`, `sort_order`) VALUES
(1, '数码电子', '手机、电脑、相机等数码产品', 1),
(2, '艺术收藏', '书画、瓷器、玉器等收藏品', 2),
(3, '珠宝首饰', '钻石、黄金、翡翠等珠宝', 3),
(4, '名表奢侈品', '名牌手表、箱包等奢侈品', 4),
(5, '房产车辆', '房产、汽车等大宗资产', 5),
(6, '其他', '其他拍卖品', 99);
