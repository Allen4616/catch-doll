-- 商品表新增规格字段
-- 执行方式: mysql -u root -p catch_doll < upgrade_goods_fields.sql

ALTER TABLE `goods` ADD COLUMN `brand` VARCHAR(50) DEFAULT NULL COMMENT '品牌' AFTER `repair_history`;
ALTER TABLE `goods` ADD COLUMN `model` VARCHAR(50) DEFAULT NULL COMMENT '型号' AFTER `brand`;
ALTER TABLE `goods` ADD COLUMN `origin_place` VARCHAR(50) DEFAULT NULL COMMENT '产地' AFTER `model`;
ALTER TABLE `goods` ADD COLUMN `has_lights` TINYINT DEFAULT 0 COMMENT '灯光系统（0否/1是）' AFTER `origin_place`;
ALTER TABLE `goods` ADD COLUMN `control_system` TINYINT DEFAULT 0 COMMENT '控制系统（0无/1有）' AFTER `has_lights`;
ALTER TABLE `goods` ADD COLUMN `decor_panel` VARCHAR(20) DEFAULT NULL COMMENT '装饰面板（亚克力/吸塑）' AFTER `control_system`;
ALTER TABLE `goods` ADD COLUMN `body_material` VARCHAR(30) DEFAULT NULL COMMENT '机身材质' AFTER `decor_panel`;
ALTER TABLE `goods` ADD COLUMN `screen_type` VARCHAR(20) DEFAULT NULL COMMENT '屏幕类型' AFTER `body_material`;
ALTER TABLE `goods` ADD COLUMN `claw_adjust` TINYINT DEFAULT 0 COMMENT '爪力调节（0不可/1可）' AFTER `screen_type`;
ALTER TABLE `goods` ADD COLUMN `pay_type` VARCHAR(20) DEFAULT NULL COMMENT '支付方式（投币/扫码）' AFTER `claw_adjust`;
ALTER TABLE `goods` ADD COLUMN `age_range` VARCHAR(20) DEFAULT NULL COMMENT '适用年龄段' AFTER `pay_type`;
ALTER TABLE `goods` ADD COLUMN `device_type` VARCHAR(30) DEFAULT NULL COMMENT '设备种类' AFTER `age_range`;
ALTER TABLE `goods` ADD COLUMN `theme_style` VARCHAR(30) DEFAULT NULL COMMENT '主题风格' AFTER `device_type`;
ALTER TABLE `goods` ADD COLUMN `applicable_gender` VARCHAR(10) DEFAULT NULL COMMENT '适用性别' AFTER `theme_style`;
ALTER TABLE `goods` ADD COLUMN `province` VARCHAR(20) DEFAULT NULL COMMENT '省份' AFTER `applicable_gender`;
ALTER TABLE `goods` ADD COLUMN `city` VARCHAR(20) DEFAULT NULL COMMENT '城市' AFTER `province`;

-- 添加索引
ALTER TABLE `goods` ADD INDEX `idx_brand` (`brand`);
ALTER TABLE `goods` ADD INDEX `idx_price` (`price`);
ALTER TABLE `goods` ADD INDEX `idx_province` (`province`);
ALTER TABLE `goods` ADD INDEX `idx_city` (`city`);