-- 拼团活动表
CREATE TABLE IF NOT EXISTS `group_buy_activity` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '拼团活动ID',
  `activity_name` VARCHAR(100) NOT NULL COMMENT '活动名称',
  `goods_id` BIGINT NOT NULL COMMENT '商品ID',
  `group_price` DECIMAL(10,2) NOT NULL COMMENT '拼团价',
  `original_price` DECIMAL(10,2) DEFAULT NULL COMMENT '原价',
  `required_count` INT NOT NULL DEFAULT 2 COMMENT '成团人数',
  `limit_per_user` INT DEFAULT 1 COMMENT '限购',
  `expire_hours` INT DEFAULT 24 COMMENT '拼团有效时长（小时）',
  `start_time` DATETIME NOT NULL COMMENT '开始时间',
  `end_time` DATETIME NOT NULL COMMENT '结束时间',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态: 0-未开始 1-进行中 2-已结束',
  `description` VARCHAR(500) DEFAULT NULL COMMENT '拼团说明',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标记',
  PRIMARY KEY (`id`),
  KEY `idx_goods_id` (`goods_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='拼团活动表';