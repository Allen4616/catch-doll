-- 2.0 Phase 1 数据库升级脚本
-- 执行前请先在测试库验证
-- 建议执行方式:
-- mysql -u root -p catch_doll < upgrade_v2_phase1.sql

-- ============================================
-- 1. 用户与企业信息扩展
-- ============================================

ALTER TABLE `sys_user` ADD COLUMN `user_category` TINYINT NOT NULL DEFAULT 1 COMMENT '用户分类: 1-普通用户 2-企业用户' AFTER `user_type`;
ALTER TABLE `sys_user` ADD COLUMN `real_name` VARCHAR(50) DEFAULT NULL COMMENT '真实姓名' AFTER `nickname`;
ALTER TABLE `sys_user` ADD COLUMN `company_name` VARCHAR(100) DEFAULT NULL COMMENT '企业名称' AFTER `real_name`;
ALTER TABLE `sys_user` ADD COLUMN `company_credit_code` VARCHAR(50) DEFAULT NULL COMMENT '统一社会信用代码' AFTER `company_name`;
ALTER TABLE `sys_user` ADD COLUMN `company_contact_name` VARCHAR(50) DEFAULT NULL COMMENT '企业联系人' AFTER `company_credit_code`;
ALTER TABLE `sys_user` ADD COLUMN `company_contact_phone` VARCHAR(20) DEFAULT NULL COMMENT '企业联系人电话' AFTER `company_contact_name`;
ALTER TABLE `sys_user` ADD COLUMN `company_bank_name` VARCHAR(100) DEFAULT NULL COMMENT '企业开户行' AFTER `company_contact_phone`;
ALTER TABLE `sys_user` ADD COLUMN `company_bank_account` VARCHAR(50) DEFAULT NULL COMMENT '企业银行账号' AFTER `company_bank_name`;
ALTER TABLE `sys_user` ADD COLUMN `company_cert_status` TINYINT NOT NULL DEFAULT 0 COMMENT '企业认证状态: 0-未认证 1-待审核 2-已通过 3-已拒绝' AFTER `company_bank_account`;
ALTER TABLE `sys_user` ADD COLUMN `member_level` TINYINT NOT NULL DEFAULT 0 COMMENT '会员等级' AFTER `company_cert_status`;
ALTER TABLE `sys_user` ADD COLUMN `growth_value` INT NOT NULL DEFAULT 0 COMMENT '成长值' AFTER `member_level`;
ALTER TABLE `sys_user` ADD COLUMN `last_login_ip` VARCHAR(50) DEFAULT NULL COMMENT '最后登录IP' AFTER `last_login_time`;

ALTER TABLE `sys_user` ADD INDEX `idx_user_category` (`user_category`);
ALTER TABLE `sys_user` ADD INDEX `idx_company_cert_status` (`company_cert_status`);

-- ============================================
-- 2. 店铺信息扩展
-- ============================================

ALTER TABLE `shop_info` ADD COLUMN `shop_status` TINYINT NOT NULL DEFAULT 1 COMMENT '店铺状态: 0-禁用 1-正常' AFTER `audit_status`;
ALTER TABLE `shop_info` ADD COLUMN `contact_name` VARCHAR(50) DEFAULT NULL COMMENT '联系人' AFTER `shop_desc`;
ALTER TABLE `shop_info` ADD COLUMN `province` VARCHAR(20) DEFAULT NULL COMMENT '省' AFTER `contact_phone`;
ALTER TABLE `shop_info` ADD COLUMN `city` VARCHAR(20) DEFAULT NULL COMMENT '市' AFTER `province`;
ALTER TABLE `shop_info` ADD COLUMN `district` VARCHAR(20) DEFAULT NULL COMMENT '区' AFTER `city`;
ALTER TABLE `shop_info` ADD COLUMN `detail_address` VARCHAR(255) DEFAULT NULL COMMENT '详细地址' AFTER `district`;
ALTER TABLE `shop_info` ADD COLUMN `service_score` DECIMAL(3,2) NOT NULL DEFAULT 5.00 COMMENT '服务评分' AFTER `audit_time`;
ALTER TABLE `shop_info` ADD COLUMN `delivery_score` DECIMAL(3,2) NOT NULL DEFAULT 5.00 COMMENT '发货评分' AFTER `service_score`;
ALTER TABLE `shop_info` ADD COLUMN `description_score` DECIMAL(3,2) NOT NULL DEFAULT 5.00 COMMENT '描述评分' AFTER `delivery_score`;
ALTER TABLE `shop_info` ADD COLUMN `certified_flag` TINYINT NOT NULL DEFAULT 0 COMMENT '平台认证商家标记' AFTER `description_score`;
ALTER TABLE `shop_info` ADD COLUMN `settle_cycle` VARCHAR(20) DEFAULT NULL COMMENT '结算周期' AFTER `certified_flag`;

-- ============================================
-- 3. 商品信息扩展
-- ============================================

ALTER TABLE `goods` ADD COLUMN `goods_sub_type` VARCHAR(30) DEFAULT NULL COMMENT '商品细分类' AFTER `goods_type`;
ALTER TABLE `goods` ADD COLUMN `support_public_transfer` TINYINT NOT NULL DEFAULT 0 COMMENT '是否支持对公转账' AFTER `goods_sub_type`;
ALTER TABLE `goods` ADD COLUMN `freight_type` TINYINT NOT NULL DEFAULT 1 COMMENT '运费类型: 1-固定运费 2-运费模板 3-线下确认' AFTER `support_public_transfer`;
ALTER TABLE `goods` ADD COLUMN `fixed_freight_amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '固定运费' AFTER `freight_type`;
ALTER TABLE `goods` ADD COLUMN `freight_template_id` BIGINT DEFAULT NULL COMMENT '运费模板ID' AFTER `fixed_freight_amount`;
ALTER TABLE `goods` ADD COLUMN `support_self_pickup` TINYINT NOT NULL DEFAULT 0 COMMENT '是否支持自提' AFTER `freight_template_id`;
ALTER TABLE `goods` ADD COLUMN `ladder_pricing_enabled` TINYINT NOT NULL DEFAULT 0 COMMENT '是否开启阶梯价' AFTER `support_self_pickup`;
ALTER TABLE `goods` ADD COLUMN `compatibility_desc` VARCHAR(500) DEFAULT NULL COMMENT '兼容性说明' AFTER `ladder_pricing_enabled`;
ALTER TABLE `goods` ADD COLUMN `inspection_video_url` VARCHAR(500) DEFAULT NULL COMMENT '验机视频地址' AFTER `compatibility_desc`;
ALTER TABLE `goods` ADD COLUMN `inspection_video_cover` VARCHAR(500) DEFAULT NULL COMMENT '验机视频封面' AFTER `inspection_video_url`;
ALTER TABLE `goods` ADD COLUMN `inspection_required` TINYINT NOT NULL DEFAULT 0 COMMENT '是否要求验机视频' AFTER `inspection_video_cover`;
ALTER TABLE `goods` ADD COLUMN `certification_status` TINYINT NOT NULL DEFAULT 0 COMMENT '认证状态: 0-未申请 1-待分配 2-待验机 3-待审核 4-已通过 5-已拒绝' AFTER `inspection_required`;
ALTER TABLE `goods` ADD COLUMN `certification_label` VARCHAR(100) DEFAULT NULL COMMENT '认证标签' AFTER `certification_status`;
ALTER TABLE `goods` ADD COLUMN `certification_id` BIGINT DEFAULT NULL COMMENT '认证记录ID' AFTER `certification_label`;
ALTER TABLE `goods` ADD COLUMN `quality_tag_json` VARCHAR(500) DEFAULT NULL COMMENT '品质标签JSON' AFTER `certification_id`;

ALTER TABLE `goods` ADD INDEX `idx_freight_template_id` (`freight_template_id`);
ALTER TABLE `goods` ADD INDEX `idx_certification_status` (`certification_status`);
ALTER TABLE `goods` ADD INDEX `idx_ladder_pricing_enabled` (`ladder_pricing_enabled`);

-- ============================================
-- 4. 订单信息扩展
-- ============================================

ALTER TABLE `order` ADD COLUMN `buyer_user_type` TINYINT NOT NULL DEFAULT 1 COMMENT '买家类型: 1-普通用户 2-企业用户' AFTER `user_id`;
ALTER TABLE `order` ADD COLUMN `pay_status` TINYINT NOT NULL DEFAULT 0 COMMENT '支付状态: 0-待支付 1-支付中 2-已支付 3-已关闭 4-支付失败 5-待审核 6-已拒绝' AFTER `pay_type`;
ALTER TABLE `order` ADD COLUMN `pay_voucher_url` VARCHAR(500) DEFAULT NULL COMMENT '支付凭证' AFTER `pay_status`;
ALTER TABLE `order` ADD COLUMN `pay_confirm_time` DATETIME DEFAULT NULL COMMENT '确认收款时间' AFTER `pay_time`;
ALTER TABLE `order` ADD COLUMN `pay_confirm_by` BIGINT DEFAULT NULL COMMENT '确认收款管理员ID' AFTER `pay_confirm_time`;
ALTER TABLE `order` ADD COLUMN `freight_status` TINYINT NOT NULL DEFAULT 0 COMMENT '运费状态: 0-无需确认 1-待确认 2-已确认' AFTER `freight`;
ALTER TABLE `order` ADD COLUMN `freight_confirm_time` DATETIME DEFAULT NULL COMMENT '运费确认时间' AFTER `freight_status`;
ALTER TABLE `order` ADD COLUMN `freight_confirm_by` BIGINT DEFAULT NULL COMMENT '运费确认人' AFTER `freight_confirm_time`;
ALTER TABLE `order` ADD COLUMN `enterprise_invoice_flag` TINYINT NOT NULL DEFAULT 0 COMMENT '是否企业发票' AFTER `freight_confirm_by`;
ALTER TABLE `order` ADD COLUMN `buyer_remark` VARCHAR(500) DEFAULT NULL COMMENT '买家备注' AFTER `remark`;
ALTER TABLE `order` ADD COLUMN `merchant_remark` VARCHAR(500) DEFAULT NULL COMMENT '商家备注' AFTER `buyer_remark`;
ALTER TABLE `order` ADD COLUMN `close_reason` VARCHAR(255) DEFAULT NULL COMMENT '关闭原因' AFTER `merchant_remark`;

ALTER TABLE `order` MODIFY COLUMN `pay_type` INT COMMENT '支付方式: 1-微信 2-支付宝 3-对公转账';
ALTER TABLE `order` MODIFY COLUMN `order_status` INT DEFAULT 0 COMMENT '状态: 0-待支付 1-待发货 2-待收货 3-已完成 4-已取消 5-退款中 6-已退款 7-待确认运费 8-待确认收款';
ALTER TABLE `order` ADD COLUMN `archived` TINYINT DEFAULT 0 COMMENT '是否归档: 0-否 1-是' AFTER `order_status`;

ALTER TABLE `order` ADD INDEX `idx_pay_status` (`pay_status`);
ALTER TABLE `order` ADD INDEX `idx_freight_status` (`freight_status`);

-- ============================================
-- 5. 订单项扩展
-- ============================================

ALTER TABLE `order_item` ADD COLUMN `sku_name` VARCHAR(100) DEFAULT NULL COMMENT 'SKU名称' AFTER `goods_name`;
ALTER TABLE `order_item` ADD COLUMN `sku_spec` VARCHAR(200) DEFAULT NULL COMMENT 'SKU规格' AFTER `sku_name`;
ALTER TABLE `order_item` ADD COLUMN `unit` VARCHAR(20) DEFAULT NULL COMMENT '单位' AFTER `sku_spec`;
ALTER TABLE `order_item` ADD COLUMN `goods_type` TINYINT DEFAULT NULL COMMENT '商品类型快照' AFTER `unit`;
ALTER TABLE `order_item` ADD COLUMN `certification_label_snapshot` VARCHAR(100) DEFAULT NULL COMMENT '认证标签快照' AFTER `goods_type`;
ALTER TABLE `order_item` ADD COLUMN `inspection_video_snapshot` VARCHAR(500) DEFAULT NULL COMMENT '验机视频快照' AFTER `certification_label_snapshot`;
ALTER TABLE `order_item` ADD COLUMN `ladder_rule_snapshot` VARCHAR(500) DEFAULT NULL COMMENT '阶梯价规则快照' AFTER `inspection_video_snapshot`;
ALTER TABLE `order_item` ADD COLUMN `freight_rule_snapshot` VARCHAR(500) DEFAULT NULL COMMENT '运费规则快照' AFTER `ladder_rule_snapshot`;

-- ============================================
-- 6. 阶梯价
-- ============================================

CREATE TABLE IF NOT EXISTS `goods_ladder_price` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `goods_id` BIGINT NOT NULL COMMENT '商品ID',
  `start_quantity` INT NOT NULL COMMENT '起始数量',
  `end_quantity` INT DEFAULT NULL COMMENT '截止数量, NULL表示无限',
  `unit_price` DECIMAL(10,2) NOT NULL COMMENT '单价',
  `sort` INT NOT NULL DEFAULT 0 COMMENT '排序',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标记',
  PRIMARY KEY (`id`),
  KEY `idx_goods_id` (`goods_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品阶梯价格表';

-- ============================================
-- 7. 运费模板
-- ============================================

CREATE TABLE IF NOT EXISTS `freight_template` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '模板ID',
  `template_name` VARCHAR(100) NOT NULL COMMENT '模板名称',
  `owner_type` TINYINT NOT NULL DEFAULT 2 COMMENT '归属类型: 1-平台 2-商家',
  `owner_id` BIGINT NOT NULL COMMENT '归属ID',
  `charge_mode` TINYINT NOT NULL DEFAULT 1 COMMENT '计费方式: 1-按件 2-按重量 3-按体积',
  `template_scope` TINYINT NOT NULL DEFAULT 1 COMMENT '模板范围: 1-私有 2-公共',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
  `audit_status` TINYINT NOT NULL DEFAULT 1 COMMENT '审核状态: 0-待审核 1-通过 2-拒绝',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标记',
  PRIMARY KEY (`id`),
  KEY `idx_owner` (`owner_type`, `owner_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='运费模板表';

CREATE TABLE IF NOT EXISTS `freight_template_rule` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '规则ID',
  `template_id` BIGINT NOT NULL COMMENT '模板ID',
  `region_code` VARCHAR(50) DEFAULT NULL COMMENT '地区编码',
  `region_name` VARCHAR(100) NOT NULL COMMENT '地区名称',
  `first_unit` DECIMAL(10,2) NOT NULL DEFAULT 1.00 COMMENT '首件/首重/首体积',
  `first_amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '首费',
  `additional_unit` DECIMAL(10,2) NOT NULL DEFAULT 1.00 COMMENT '续件/续重/续体积',
  `additional_amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '续费',
  `sort` INT NOT NULL DEFAULT 0 COMMENT '排序',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标记',
  PRIMARY KEY (`id`),
  KEY `idx_template_id` (`template_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='运费模板规则表';

-- ============================================
-- 8. 对公转账
-- ============================================

CREATE TABLE IF NOT EXISTS `public_transfer_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `order_id` BIGINT NOT NULL COMMENT '订单ID',
  `order_no` VARCHAR(50) NOT NULL COMMENT '订单号',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `shop_id` BIGINT NOT NULL COMMENT '商家ID',
  `transfer_amount` DECIMAL(10,2) NOT NULL COMMENT '转账金额',
  `voucher_url` VARCHAR(500) DEFAULT NULL COMMENT '转账凭证',
  `voucher_remark` VARCHAR(500) DEFAULT NULL COMMENT '凭证备注',
  `bank_name` VARCHAR(100) DEFAULT NULL COMMENT '收款银行',
  `bank_account` VARCHAR(50) DEFAULT NULL COMMENT '收款账号',
  `transfer_serial_no` VARCHAR(100) DEFAULT NULL COMMENT '流水号',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态: 0-待审核 1-已确认 2-已拒绝',
  `audit_by` BIGINT DEFAULT NULL COMMENT '审核人',
  `audit_time` DATETIME DEFAULT NULL COMMENT '审核时间',
  `audit_remark` VARCHAR(500) DEFAULT NULL COMMENT '审核备注',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标记',
  PRIMARY KEY (`id`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='对公转账记录表';

-- ============================================
-- 9. 认证中心
-- ============================================

CREATE TABLE IF NOT EXISTS `certification_apply` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '申请ID',
  `apply_no` VARCHAR(50) NOT NULL COMMENT '申请单号',
  `goods_id` BIGINT NOT NULL COMMENT '商品ID',
  `shop_id` BIGINT NOT NULL COMMENT '商家ID',
  `apply_user_id` BIGINT NOT NULL COMMENT '申请人ID',
  `certification_type` TINYINT NOT NULL COMMENT '认证类型: 1-线上视频认证 2-线下实物认证',
  `inspection_video_url` VARCHAR(500) DEFAULT NULL COMMENT '验机视频',
  `inspection_requirements` VARCHAR(500) DEFAULT NULL COMMENT '验机要求',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态: 0-待分配 1-待验机 2-待审核 3-已通过 4-已拒绝',
  `appoint_time` DATETIME DEFAULT NULL COMMENT '预约时间',
  `audit_by` BIGINT DEFAULT NULL COMMENT '审核人',
  `audit_time` DATETIME DEFAULT NULL COMMENT '审核时间',
  `audit_remark` VARCHAR(500) DEFAULT NULL COMMENT '审核备注',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标记',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_apply_no` (`apply_no`),
  KEY `idx_goods_status` (`goods_id`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='认证申请表';

CREATE TABLE IF NOT EXISTS `inspection_task` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '任务ID',
  `apply_id` BIGINT NOT NULL COMMENT '申请ID',
  `goods_id` BIGINT NOT NULL COMMENT '商品ID',
  `shop_id` BIGINT NOT NULL COMMENT '商家ID',
  `inspector_id` BIGINT DEFAULT NULL COMMENT '验机师ID',
  `task_status` TINYINT NOT NULL DEFAULT 0 COMMENT '任务状态: 0-待接单 1-已接单 2-已预约 3-验机中 4-已完成 5-已取消',
  `plan_time` DATETIME DEFAULT NULL COMMENT '计划时间',
  `accept_time` DATETIME DEFAULT NULL COMMENT '接单时间',
  `start_time` DATETIME DEFAULT NULL COMMENT '开始时间',
  `finish_time` DATETIME DEFAULT NULL COMMENT '完成时间',
  `contact_name` VARCHAR(50) DEFAULT NULL COMMENT '联系人',
  `contact_phone` VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
  `address` VARCHAR(255) DEFAULT NULL COMMENT '验机地址',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标记',
  PRIMARY KEY (`id`),
  KEY `idx_apply_id` (`apply_id`),
  KEY `idx_inspector_id` (`inspector_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='验机任务表';

CREATE TABLE IF NOT EXISTS `inspection_report` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '报告ID',
  `task_id` BIGINT NOT NULL COMMENT '任务ID',
  `apply_id` BIGINT NOT NULL COMMENT '申请ID',
  `goods_id` BIGINT NOT NULL COMMENT '商品ID',
  `inspector_id` BIGINT NOT NULL COMMENT '验机师ID',
  `report_no` VARCHAR(50) NOT NULL COMMENT '报告编号',
  `report_content` TEXT COMMENT '报告内容',
  `report_images` TEXT COMMENT '报告图片',
  `report_video_url` VARCHAR(500) DEFAULT NULL COMMENT '报告视频',
  `inspection_result` TINYINT NOT NULL DEFAULT 1 COMMENT '验机结论: 1-通过 2-不通过 3-建议复检',
  `suggestion` VARCHAR(500) DEFAULT NULL COMMENT '建议',
  `submit_time` DATETIME DEFAULT NULL COMMENT '提交时间',
  `audit_status` TINYINT NOT NULL DEFAULT 0 COMMENT '审核状态: 0-待审核 1-通过 2-拒绝',
  `audit_by` BIGINT DEFAULT NULL COMMENT '审核人',
  `audit_time` DATETIME DEFAULT NULL COMMENT '审核时间',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标记',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_report_no` (`report_no`),
  KEY `idx_task_id` (`task_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='验机报告表';

CREATE TABLE IF NOT EXISTS `goods_certification` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '认证记录ID',
  `goods_id` BIGINT NOT NULL COMMENT '商品ID',
  `apply_id` BIGINT NOT NULL COMMENT '申请ID',
  `report_id` BIGINT NOT NULL COMMENT '报告ID',
  `certification_type` TINYINT NOT NULL COMMENT '认证类型',
  `certification_label` VARCHAR(100) DEFAULT NULL COMMENT '认证标签',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0-失效 1-有效',
  `valid_start_time` DATETIME DEFAULT NULL COMMENT '生效时间',
  `valid_end_time` DATETIME DEFAULT NULL COMMENT '失效时间',
  `issued_by` BIGINT DEFAULT NULL COMMENT '签发人',
  `issued_time` DATETIME DEFAULT NULL COMMENT '签发时间',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标记',
  PRIMARY KEY (`id`),
  KEY `idx_goods_id` (`goods_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品认证表';

-- ============================================
-- 10. 审计日志
-- ============================================

CREATE TABLE IF NOT EXISTS `operation_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  `operator_id` BIGINT DEFAULT NULL COMMENT '操作人ID',
  `operator_role` TINYINT DEFAULT NULL COMMENT '操作人角色',
  `biz_type` VARCHAR(50) DEFAULT NULL COMMENT '业务类型',
  `biz_id` BIGINT DEFAULT NULL COMMENT '业务ID',
  `action` VARCHAR(100) DEFAULT NULL COMMENT '动作',
  `request_path` VARCHAR(255) DEFAULT NULL COMMENT '请求路径',
  `request_method` VARCHAR(20) DEFAULT NULL COMMENT '请求方法',
  `request_param` TEXT COMMENT '请求参数',
  `result_code` INT DEFAULT NULL COMMENT '结果码',
  `result_msg` VARCHAR(255) DEFAULT NULL COMMENT '结果消息',
  `ip` VARCHAR(50) DEFAULT NULL COMMENT 'IP地址',
  `user_agent` VARCHAR(500) DEFAULT NULL COMMENT 'UA',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_operator_id` (`operator_id`),
  KEY `idx_biz_type_id` (`biz_type`, `biz_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';
