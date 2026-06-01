-- ============================================
-- 抓娃娃商城数据库初始化脚本
-- ============================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS catch_doll DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE catch_doll;

-- ============================================
-- 用户相关表
-- ============================================

-- 用户表
CREATE TABLE IF NOT EXISTS `sys_user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` VARCHAR(50) NOT NULL COMMENT '用户名',
  `password` VARCHAR(255) NOT NULL COMMENT '密码',
  `nickname` VARCHAR(50) DEFAULT NULL COMMENT '昵称',
  `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
  `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
  `user_type` TINYINT NOT NULL DEFAULT 1 COMMENT '用户类型: 1-买家 2-商家 3-管理员',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0-禁用 1-正常',
  `last_login_time` DATETIME DEFAULT NULL COMMENT '最后登录时间',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标记: 0-未删除 1-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  KEY `idx_phone` (`phone`),
  KEY `idx_user_type` (`user_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 商家信息表
CREATE TABLE IF NOT EXISTS `shop_info` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '商家ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `shop_name` VARCHAR(100) NOT NULL COMMENT '店铺名称',
  `shop_logo` VARCHAR(255) DEFAULT NULL COMMENT '店铺LOGO',
  `shop_desc` TEXT DEFAULT NULL COMMENT '店铺描述',
  `contact_phone` VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
  `business_license` VARCHAR(255) DEFAULT NULL COMMENT '营业执照图片',
  `id_card_front` VARCHAR(255) DEFAULT NULL COMMENT '身份证正面',
  `id_card_back` VARCHAR(255) DEFAULT NULL COMMENT '身份证背面',
  `bank_account` VARCHAR(50) DEFAULT NULL COMMENT '银行账号',
  `bank_name` VARCHAR(100) DEFAULT NULL COMMENT '开户行',
  `audit_status` TINYINT NOT NULL DEFAULT 0 COMMENT '审核状态: 0-待审核 1-已通过 2-已拒绝',
  `audit_remark` VARCHAR(500) DEFAULT NULL COMMENT '审核备注',
  `audit_time` DATETIME DEFAULT NULL COMMENT '审核时间',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商家信息表';

-- ============================================
-- 商品相关表
-- ============================================

-- 商品分类表
CREATE TABLE IF NOT EXISTS `goods_category` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `parent_id` BIGINT DEFAULT 0 COMMENT '父分类ID',
  `name` VARCHAR(50) NOT NULL COMMENT '分类名称',
  `icon` VARCHAR(255) DEFAULT NULL COMMENT '分类图标',
  `sort` INT DEFAULT 0 COMMENT '排序',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品分类表';

-- 商品表
CREATE TABLE IF NOT EXISTS `goods` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '商品ID',
  `shop_id` BIGINT NOT NULL COMMENT '商家ID',
  `category_id` BIGINT NOT NULL COMMENT '分类ID',
  `goods_name` VARCHAR(200) NOT NULL COMMENT '商品名称',
  `goods_desc` TEXT DEFAULT NULL COMMENT '商品描述',
  `goods_type` TINYINT NOT NULL COMMENT '商品类型: 1-新机整机 2-配件 3-二手设备',
  `price` DECIMAL(10,2) NOT NULL COMMENT '价格',
  `original_price` DECIMAL(10,2) DEFAULT NULL COMMENT '原价',
  `stock` INT NOT NULL DEFAULT 0 COMMENT '库存',
  `unit` VARCHAR(20) DEFAULT '件' COMMENT '单位',
  `images` TEXT NOT NULL COMMENT '商品图片(JSON数组)',
  `detail_images` TEXT DEFAULT NULL COMMENT '详情图片(JSON数组)',
  `specs` JSON DEFAULT NULL COMMENT '规格(JSON)',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态: 0-待审核 1-上架 2-下架 3-审核拒绝',
  `audit_remark` VARCHAR(500) DEFAULT NULL COMMENT '审核备注',
  `sales` INT DEFAULT 0 COMMENT '销量',
  `view_count` INT DEFAULT 0 COMMENT '浏览量',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标记: 0-未删除 1-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_shop_id` (`shop_id`),
  KEY `idx_category_id` (`category_id`),
  KEY `idx_goods_type` (`goods_type`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

-- 商品SKU表
CREATE TABLE IF NOT EXISTS `goods_sku` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'SKU ID',
  `goods_id` BIGINT NOT NULL COMMENT '商品ID',
  `sku_name` VARCHAR(100) NOT NULL COMMENT 'SKU名称',
  `sku_specs` JSON DEFAULT NULL COMMENT '规格属性(JSON)',
  `price` DECIMAL(10,2) NOT NULL COMMENT '价格',
  `stock` INT NOT NULL DEFAULT 0 COMMENT '库存',
  `sales` INT DEFAULT 0 COMMENT '销量',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_goods_id` (`goods_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品SKU表';

-- 商品收藏表
CREATE TABLE IF NOT EXISTS `goods_collect` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '收藏ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `goods_id` BIGINT NOT NULL COMMENT '商品ID',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_goods` (`user_id`, `goods_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_goods_id` (`goods_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品收藏表';

-- ============================================
-- 订单相关表
-- ============================================

-- 购物车表
CREATE TABLE IF NOT EXISTS `cart` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '购物车ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `goods_id` BIGINT NOT NULL COMMENT '商品ID',
  `sku_id` BIGINT DEFAULT NULL COMMENT 'SKU ID',
  `quantity` INT NOT NULL DEFAULT 1 COMMENT '数量',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_goods_id` (`goods_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='购物车表';

-- 订单表
CREATE TABLE IF NOT EXISTS `orders` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '订单ID',
  `order_no` VARCHAR(32) NOT NULL COMMENT '订单编号',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `shop_id` BIGINT NOT NULL COMMENT '商家ID',
  `total_amount` DECIMAL(10,2) NOT NULL COMMENT '订单总金额',
  `discount_amount` DECIMAL(10,2) DEFAULT 0.00 COMMENT '优惠金额',
  `pay_amount` DECIMAL(10,2) NOT NULL COMMENT '实付金额',
  `pay_type` TINYINT DEFAULT NULL COMMENT '支付方式: 1-微信 2-支付宝',
  `pay_time` DATETIME DEFAULT NULL COMMENT '支付时间',
  `order_status` TINYINT NOT NULL DEFAULT 0 COMMENT '订单状态: 0-待支付 1-待发货 2-待收货 3-已完成 4-已取消 5-退款中 6-已退款',
  `receiver_name` VARCHAR(50) NOT NULL COMMENT '收货人姓名',
  `receiver_phone` VARCHAR(20) NOT NULL COMMENT '收货人电话',
  `receiver_address` VARCHAR(255) NOT NULL COMMENT '收货地址',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '订单备注',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_shop_id` (`shop_id`),
  KEY `idx_order_status` (`order_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- 订单商品表
CREATE TABLE IF NOT EXISTS `order_item` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '订单商品ID',
  `order_id` BIGINT NOT NULL COMMENT '订单ID',
  `goods_id` BIGINT NOT NULL COMMENT '商品ID',
  `sku_id` BIGINT DEFAULT NULL COMMENT 'SKU ID',
  `goods_name` VARCHAR(200) NOT NULL COMMENT '商品名称',
  `goods_image` VARCHAR(255) NOT NULL COMMENT '商品图片',
  `price` DECIMAL(10,2) NOT NULL COMMENT '单价',
  `quantity` INT NOT NULL COMMENT '数量',
  `total_price` DECIMAL(10,2) NOT NULL COMMENT '小计',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_goods_id` (`goods_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单商品表';

-- ============================================
-- 收货地址表
-- ============================================

CREATE TABLE IF NOT EXISTS `user_address` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '地址ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `receiver_name` VARCHAR(50) NOT NULL COMMENT '收货人',
  `receiver_phone` VARCHAR(20) NOT NULL COMMENT '联系电话',
  `province` VARCHAR(50) NOT NULL COMMENT '省份',
  `city` VARCHAR(50) NOT NULL COMMENT '城市',
  `district` VARCHAR(50) NOT NULL COMMENT '区县',
  `detail_address` VARCHAR(255) NOT NULL COMMENT '详细地址',
  `is_default` TINYINT NOT NULL DEFAULT 0 COMMENT '是否默认: 0-否 1-是',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收货地址表';

-- ============================================
-- 运营相关表
-- ============================================

-- 轮播图表
CREATE TABLE IF NOT EXISTS `banner` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '轮播ID',
  `title` VARCHAR(100) NOT NULL COMMENT '标题',
  `image_url` VARCHAR(255) NOT NULL COMMENT '图片地址',
  `link_type` TINYINT DEFAULT 1 COMMENT '链接类型: 1-商品 2-分类 3-外链 4-无',
  `link_url` VARCHAR(255) DEFAULT NULL COMMENT '链接地址',
  `sort` INT DEFAULT 0 COMMENT '排序',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='轮播图表';

-- 公告表
CREATE TABLE IF NOT EXISTS `notice` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '公告ID',
  `title` VARCHAR(200) NOT NULL COMMENT '标题',
  `content` TEXT NOT NULL COMMENT '内容',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0-下架 1-上架',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告表';

-- ============================================
-- 初始数据
-- ============================================

-- 初始化管理员账号 (admin/123456)
INSERT INTO `sys_user` (`username`, `password`, `nickname`, `user_type`, `status`) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '管理员', 3, 1);

-- 初始化商品分类
INSERT INTO `goods_category` (`id`, `parent_id`, `name`, `icon`, `sort`, `status`) VALUES
(1, 0, '游艺整机', '/static/category-preview-grid.png', 1, 1),
(2, 1, '娃娃机/礼品机类', '/static/category-preview-grid.png', 1, 1),
(3, 2, '标准抓娃娃机', '/static/category-preview-grid.png', 1, 1),
(4, 2, '剪刀机/切割机', '/static/category-preview-grid.png', 2, 1),
(5, 2, '扭蛋机/售卡机', '/static/category-preview-grid.png', 3, 1),
(6, 2, '自动售货/盲盒机', '/static/category-preview-grid.png', 4, 1),
(7, 1, '捕鱼机/大型机台', '/static/category-preview-grid.png', 2, 1),
(8, 7, '4/6/8人位捕鱼机', '/static/category-preview-grid.png', 1, 1),
(9, 7, '立式平板捕鱼机', '/static/category-preview-grid.png', 2, 1),
(10, 7, '模拟赛车/摩托车', '/static/category-preview-grid.png', 3, 1),
(11, 7, 'VR/射击/跳舞机', '/static/category-preview-grid.png', 4, 1),
(12, 1, '儿童/亲子类', '/static/category-preview-grid.png', 3, 1),
(13, 12, '视频摇摇车', '/static/category-preview-grid.png', 1, 1),
(14, 12, '互动打地鼠/滚珠机', '/static/category-preview-grid.png', 2, 1),
(15, 12, '室内小型投篮机', '/static/category-preview-grid.png', 3, 1),
(16, 0, '核心电控', '/static/category-preview-grid.png', 2, 1),
(17, 16, '主板/程序系统', '/static/category-preview-grid.png', 1, 1),
(18, 17, '娃娃机主板(冠兴/飞络等)', '/static/category-preview-grid.png', 1, 1),
(19, 17, '捕鱼机程序/解密卡/IC卡', '/static/category-preview-grid.png', 2, 1),
(20, 17, '游戏数据卡/加密狗', '/static/category-preview-grid.png', 3, 1),
(21, 16, '控制/驱动电路', '/static/category-preview-grid.png', 2, 1),
(22, 21, 'I/O板/信号转换板', '/static/category-preview-grid.png', 1, 1),
(23, 21, '功放/音频处理模块', '/static/category-preview-grid.png', 2, 1),
(24, 21, '驱动芯片/电机控制模块', '/static/category-preview-grid.png', 3, 1),
(25, 0, '机械结构', '/static/category-preview-grid.png', 3, 1),
(26, 25, '抓取系统(天车)', '/static/category-preview-grid.png', 1, 1),
(27, 26, '天车总成(标准/高速/静音)', '/static/category-preview-grid.png', 1, 1),
(28, 26, '爪子/线圈(大/中/小/特大)', '/static/category-preview-grid.png', 2, 1),
(29, 26, '传动皮带/齿轮/不锈钢绳', '/static/category-preview-grid.png', 3, 1),
(30, 25, '操控外设', '/static/category-preview-grid.png', 2, 1),
(31, 30, '专业摇杆(三和款/通用型)', '/static/category-preview-grid.png', 1, 1),
(32, 30, '带灯按钮/彩色按钮', '/static/category-preview-grid.png', 2, 1),
(33, 30, '投币器/纸币器/扫码支付盒', '/static/category-preview-grid.png', 3, 1),
(34, 0, '二手/回收', '/static/category-preview-grid.png', 4, 1),
(35, 34, '二手整机', '/static/category-preview-grid.png', 1, 1),
(36, 35, '二手娃娃机(9成新/翻新)', '/static/category-preview-grid.png', 1, 1),
(37, 35, '二手大型机台/机壳框架', '/static/category-preview-grid.png', 2, 1),
(38, 34, '拆机配件', '/static/category-preview-grid.png', 2, 1),
(39, 38, '原装拆机主板/显示屏', '/static/category-preview-grid.png', 1, 1),
(40, 38, '二手天车/电机/电源', '/static/category-preview-grid.png', 2, 1),
(41, 0, '耗材/环境', '/static/category-preview-grid.png', 5, 1),
(42, 41, '礼品/代币', '/static/category-preview-grid.png', 1, 1),
(43, 42, '填充公仔/正版授权玩偶', '/static/category-preview-grid.png', 1, 1),
(44, 42, '盲盒礼品/动漫周边', '/static/category-preview-grid.png', 2, 1),
(45, 42, '游戏代币(防伪/通用)', '/static/category-preview-grid.png', 3, 1),
(46, 41, '电源/外观', '/static/category-preview-grid.png', 2, 1),
(47, 46, '专用大功率电源(110/220V)', '/static/category-preview-grid.png', 1, 1),
(48, 46, 'LED炫彩灯条/吸塑灯箱', '/static/category-preview-grid.png', 2, 1),
(49, 46, '机身装饰贴纸/铝材框架', '/static/category-preview-grid.png', 3, 1);

-- 初始化轮播图
INSERT INTO `banner` (`title`, `image_url`, `link_type`, `sort`, `status`) VALUES
('首页轮播1', 'https://via.placeholder.com/750x300/ff6b6b/ffffff?text=Banner1', 4, 1, 1),
('首页轮播2', 'https://via.placeholder.com/750x300/4ecdc4/ffffff?text=Banner2', 4, 2, 1);

-- 初始化公告
INSERT INTO `notice` (`title`, `content`, `status`) VALUES
('欢迎来到抓娃娃商城', '这里是抓娃娃机交易平台，您可以在这里购买整机、配件和二手设备。', 1);
