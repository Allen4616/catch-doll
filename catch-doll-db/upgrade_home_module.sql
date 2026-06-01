CREATE TABLE IF NOT EXISTS `home_module` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '首页模块ID',
  `module_code` VARCHAR(80) NOT NULL COMMENT '模块编码',
  `module_type` VARCHAR(40) NOT NULL COMMENT '模块类型: HERO/VIDEO/BANNER/NOTICE/GOODS_GRID/CATEGORY_NAV',
  `title` VARCHAR(120) DEFAULT NULL COMMENT '标题',
  `sub_title` VARCHAR(255) DEFAULT NULL COMMENT '副标题',
  `content_json` TEXT NOT NULL COMMENT '模块配置JSON',
  `sort` INT DEFAULT 100 COMMENT '排序',
  `status` TINYINT DEFAULT 1 COMMENT '状态: 0-停用 1-启用',
  `start_time` DATETIME DEFAULT NULL COMMENT '开始展示时间',
  `end_time` DATETIME DEFAULT NULL COMMENT '结束展示时间',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` TINYINT DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_home_module_code` (`module_code`),
  KEY `idx_home_module_status_sort` (`status`, `sort`),
  KEY `idx_home_module_type` (`module_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='小程序首页装修模块表';

INSERT INTO `home_module` (`module_code`, `module_type`, `title`, `sub_title`, `content_json`, `sort`, `status`)
VALUES
('default-hero', 'HERO', '抓娃娃商城', '验机设备、配件和服务一站采购', '{"badge":"正品保障"}', 10, 1),
('default-video', 'VIDEO', '设备视频讲解', '通过视频快速了解设备状态和玩法亮点', '{"videoUrl":"","coverUrl":"","description":"后台可配置视频地址和封面"}', 20, 0),
('default-goods-grid', 'GOODS_GRID', '推荐商品', '价格、库存、运费状态一屏可查', '{"limit":20}', 30, 1)
ON DUPLICATE KEY UPDATE `module_type` = VALUES(`module_type`);
