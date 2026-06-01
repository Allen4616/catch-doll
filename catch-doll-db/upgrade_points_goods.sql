-- 积分商品表
CREATE TABLE IF NOT EXISTS `points_goods` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '积分商品ID',
  `goods_name` VARCHAR(200) NOT NULL COMMENT '商品名称',
  `goods_desc` TEXT DEFAULT NULL COMMENT '商品描述',
  `cover_image` VARCHAR(500) DEFAULT NULL COMMENT '封面图',
  `images` TEXT DEFAULT NULL COMMENT '图片集',
  `points_price` INT NOT NULL COMMENT '积分价格',
  `price` DECIMAL(10,2) DEFAULT NULL COMMENT '实际价格',
  `stock` INT NOT NULL DEFAULT 0 COMMENT '库存',
  `exchange_count` INT DEFAULT 0 COMMENT '已兑换数量',
  `limit_per_user` INT DEFAULT 1 COMMENT '每人限购',
  `start_time` DATETIME DEFAULT NULL COMMENT '上架开始时间',
  `end_time` DATETIME DEFAULT NULL COMMENT '上架结束时间',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态: 0-待上架 1-上架 2-下架',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标记',
  PRIMARY KEY (`id`),
  KEY `idx_status` (`status`),
  KEY `idx_points_price` (`points_price`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分商品表';