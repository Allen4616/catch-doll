-- H2数据库 schema (MySQL兼容模式)

-- 用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    nickname VARCHAR(100),
    real_name VARCHAR(100),
    avatar VARCHAR(255),
    phone VARCHAR(20),
    email VARCHAR(100),
    user_category INT,
    company_name VARCHAR(200),
    company_credit_code VARCHAR(100),
    company_contact_name VARCHAR(100),
    company_contact_phone VARCHAR(20),
    company_bank_name VARCHAR(100),
    company_bank_account VARCHAR(100),
    company_cert_status INT DEFAULT 0,
    member_level INT DEFAULT 0,
    growth_value INT DEFAULT 0,
    user_type INT DEFAULT 1 COMMENT '用户类型: 1-买家 2-商家 3-管理员',
    status INT DEFAULT 1 COMMENT '状态: 0-禁用 1-正常',
    last_login_time TIMESTAMP,
    last_login_ip VARCHAR(64),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 商品分类表
CREATE TABLE IF NOT EXISTS goods_category (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    parent_id BIGINT DEFAULT 0,
    name VARCHAR(100) NOT NULL,
    icon VARCHAR(255),
    sort INT DEFAULT 0,
    status INT DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 商家信息表
CREATE TABLE IF NOT EXISTS shop_info (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    shop_name VARCHAR(100) NOT NULL,
    shop_logo VARCHAR(255),
    shop_desc VARCHAR(500),
    contact_name VARCHAR(100),
    contact_phone VARCHAR(20),
    contact_email VARCHAR(100),
    business_license VARCHAR(255),
    id_card_front VARCHAR(255),
    id_card_back VARCHAR(255),
    bank_name VARCHAR(100),
    bank_account VARCHAR(50),
    audit_status INT DEFAULT 0 COMMENT '状态: 0-待审核 1-通过 2-拒绝',
    shop_status INT DEFAULT 1,
    audit_remark VARCHAR(500),
    audit_time TIMESTAMP,
    province VARCHAR(50),
    city VARCHAR(50),
    district VARCHAR(50),
    detail_address VARCHAR(255),
    service_score DECIMAL(3,2) DEFAULT 5.00,
    delivery_score DECIMAL(3,2) DEFAULT 5.00,
    description_score DECIMAL(3,2) DEFAULT 5.00,
    certified_flag INT DEFAULT 0,
    settle_cycle VARCHAR(20),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 商品表
CREATE TABLE IF NOT EXISTS goods (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    shop_id BIGINT NOT NULL,
    category_id BIGINT NOT NULL,
    goods_name VARCHAR(200) NOT NULL,
    goods_desc TEXT,
    cover_image VARCHAR(255),
    goods_type INT DEFAULT 1 COMMENT '商品类型: 1-新机整机 2-配件 3-二手设备',
    goods_sub_type VARCHAR(30),
    images VARCHAR(1000),
    price DECIMAL(10,2) NOT NULL,
    original_price DECIMAL(10,2),
    stock INT DEFAULT 0,
    unit VARCHAR(20),
    specs VARCHAR(500),
    detail_images TEXT,
    status INT DEFAULT 0 COMMENT '状态: 0-待审核 1-上架 2-下架 3-审核拒绝',
    audit_remark VARCHAR(500),
    sales INT DEFAULT 0,
    view_count INT DEFAULT 0,
    condition_grade VARCHAR(10) COMMENT '成色等级: 99新 95新 9成新 8成新 7成新',
    usage_hours INT COMMENT '使用时长(小时)',
    production_year SMALLINT COMMENT '生产年份',
    warranty_days INT DEFAULT 0 COMMENT '质保天数',
    warranty_note VARCHAR(200) COMMENT '质保说明',
    repair_history VARCHAR(500) COMMENT '维修记录',
    support_public_transfer INT DEFAULT 0,
    freight_type INT DEFAULT 1,
    fixed_freight_amount DECIMAL(10,2),
    freight_template_id BIGINT,
    support_self_pickup INT DEFAULT 0,
    ladder_pricing_enabled INT DEFAULT 0,
    compatibility_desc VARCHAR(500),
    inspection_video_url VARCHAR(255),
    inspection_video_cover VARCHAR(255),
    inspection_required INT DEFAULT 0,
    certification_status INT DEFAULT 0,
    certification_label VARCHAR(100),
    certification_id BIGINT,
    quality_tag_json TEXT,
    brand VARCHAR(100),
    model VARCHAR(100),
    origin_place VARCHAR(100),
    has_lights INT,
    control_system INT,
    decor_panel VARCHAR(100),
    body_material VARCHAR(100),
    screen_type VARCHAR(100),
    claw_adjust INT,
    pay_type VARCHAR(100),
    age_range VARCHAR(100),
    device_type VARCHAR(100),
    theme_style VARCHAR(100),
    applicable_gender VARCHAR(100),
    province VARCHAR(50),
    city VARCHAR(50),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 商品SKU表
CREATE TABLE IF NOT EXISTS goods_sku (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    goods_id BIGINT NOT NULL,
    sku_name VARCHAR(100),
    sku_spec VARCHAR(200),
    price DECIMAL(10,2) NOT NULL,
    stock INT DEFAULT 0,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 收藏表
CREATE TABLE IF NOT EXISTS goods_collect (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    goods_id BIGINT NOT NULL,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 购物车表
CREATE TABLE IF NOT EXISTS cart (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    goods_id BIGINT NOT NULL,
    sku_id BIGINT,
    quantity INT DEFAULT 1,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 订单表
CREATE TABLE IF NOT EXISTS `order` (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_no VARCHAR(50) NOT NULL UNIQUE,
    user_id BIGINT NOT NULL,
    shop_id BIGINT NOT NULL,
    total_amount DECIMAL(10,2) NOT NULL,
    discount_amount DECIMAL(10,2) DEFAULT 0,
    pay_amount DECIMAL(10,2) NOT NULL,
    freight DECIMAL(10,2) DEFAULT 0,
    pay_type INT COMMENT '支付方式: 1-微信 2-支付宝',
    pay_time TIMESTAMP,
    order_status INT DEFAULT 0 COMMENT '状态: 0-待支付 1-待发货 2-待收货 3-已完成 4-已取消 5-退款中 6-已退款 7-待确认运费 8-待确认收款',
    archived TINYINT DEFAULT 0 COMMENT '是否归档: 0-否 1-是',
    receiver_name VARCHAR(50),
    receiver_phone VARCHAR(20),
    receiver_address VARCHAR(255),
    remark VARCHAR(500),
    ship_company VARCHAR(50) COMMENT '物流公司',
    ship_no VARCHAR(50) COMMENT '物流单号',
    ship_time TIMESTAMP COMMENT '发货时间',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 订单状态变更日志表
CREATE TABLE IF NOT EXISTS order_status_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    old_status INT COMMENT '原状态',
    new_status INT COMMENT '新状态',
    operator_id BIGINT COMMENT '操作人ID',
    operator_type INT COMMENT '操作人类型: 1-用户 2-商家 3-系统',
    remark VARCHAR(500),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 订单明细表
CREATE TABLE IF NOT EXISTS order_item (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    goods_id BIGINT NOT NULL,
    sku_id BIGINT,
    goods_name VARCHAR(200),
    cover_image VARCHAR(255),
    price DECIMAL(10,2) NOT NULL,
    quantity INT NOT NULL,
    total_price DECIMAL(10,2) NOT NULL,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 地址表
CREATE TABLE IF NOT EXISTS user_address (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    receiver_name VARCHAR(50) NOT NULL,
    receiver_phone VARCHAR(20) NOT NULL,
    province VARCHAR(50),
    city VARCHAR(50),
    district VARCHAR(50),
    detail_address VARCHAR(255),
    is_default INT DEFAULT 0,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 轮播图表
CREATE TABLE IF NOT EXISTS banner (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(100),
    image_url VARCHAR(255) NOT NULL,
    link_type INT DEFAULT 4 COMMENT '链接类型: 1-商品 2-分类 3-外链 4-无',
    link_url VARCHAR(255),
    sort INT DEFAULT 0,
    status INT DEFAULT 1,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 公告表
CREATE TABLE IF NOT EXISTS notice (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    content TEXT,
    status INT DEFAULT 1,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);-- 优惠券表
CREATE TABLE IF NOT EXISTS coupon (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    coupon_name VARCHAR(100) NOT NULL,
    coupon_type INT DEFAULT 1 COMMENT '类型: 1-满减券 2-折扣券 3-无门槛券',
    coupon_value DECIMAL(10,2) NOT NULL COMMENT '优惠券面值/折扣',
    min_amount DECIMAL(10,2) DEFAULT 0 COMMENT '最低消费金额',
    total_count INT DEFAULT 0 COMMENT '发放总量',
    remain_count INT DEFAULT 0 COMMENT '剩余数量',
    start_time TIMESTAMP,
    end_time TIMESTAMP,
    status INT DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 用户优惠券表
CREATE TABLE IF NOT EXISTS user_coupon (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    coupon_id BIGINT NOT NULL,
    coupon_name VARCHAR(100),
    coupon_type INT COMMENT '类型: 1-满减券 2-折扣券',
    coupon_value DECIMAL(10,2),
    min_amount DECIMAL(10,2),
    start_time TIMESTAMP,
    end_time TIMESTAMP,
    status INT DEFAULT 0 COMMENT '状态: 0-未使用 1-已使用 2-已过期',
    used_time TIMESTAMP,
    order_id BIGINT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 运费模板表
CREATE TABLE IF NOT EXISTS freight_template (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    template_name VARCHAR(100) NOT NULL,
    owner_type INT DEFAULT 2 COMMENT '归属类型: 1-平台 2-商家',
    owner_id BIGINT DEFAULT 0 COMMENT '归属ID',
    charge_mode INT DEFAULT 1 COMMENT '计费方式: 1-按件 2-按重量 3-按体积',
    template_scope INT DEFAULT 1 COMMENT '适用范围: 1-普通商品 2-设备 3-配件',
    status INT DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
    audit_status INT DEFAULT 1 COMMENT '审核状态: 0-待审 1-通过 2-拒绝',
    remark VARCHAR(500),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 运费模板规则表
CREATE TABLE IF NOT EXISTS freight_template_rule (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    template_id BIGINT NOT NULL,
    region_code VARCHAR(50),
    region_name VARCHAR(100) NOT NULL,
    first_unit DECIMAL(10,2) DEFAULT 1.00,
    first_amount DECIMAL(10,2) DEFAULT 0.00,
    additional_unit DECIMAL(10,2) DEFAULT 1.00,
    additional_amount DECIMAL(10,2) DEFAULT 0.00,
    sort INT DEFAULT 0,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 对公转账记录表
CREATE TABLE IF NOT EXISTS public_transfer_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    order_no VARCHAR(50) NOT NULL,
    user_id BIGINT NOT NULL,
    shop_id BIGINT NOT NULL,
    transfer_amount DECIMAL(10,2) NOT NULL,
    voucher_url VARCHAR(500),
    voucher_remark VARCHAR(500),
    bank_name VARCHAR(100),
    bank_account VARCHAR(50),
    transfer_serial_no VARCHAR(100),
    status INT DEFAULT 0 COMMENT '状态: 0-待审核 1-审核通过 2-审核拒绝',
    audit_by BIGINT,
    audit_time TIMESTAMP,
    audit_remark VARCHAR(500),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 认证申请表
CREATE TABLE IF NOT EXISTS certification_apply (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    apply_no VARCHAR(50) NOT NULL UNIQUE,
    goods_id BIGINT NOT NULL,
    shop_id BIGINT NOT NULL,
    apply_user_id BIGINT NOT NULL,
    certification_type INT NOT NULL COMMENT '认证类型: 1-验机 2-官方认证 3-平台认证',
    inspection_video_url VARCHAR(500),
    inspection_requirements VARCHAR(500),
    status INT DEFAULT 0 COMMENT '状态: 0-待分配 1-待验机 2-待审核 3-已通过 4-已拒绝',
    appoint_time TIMESTAMP,
    audit_by BIGINT,
    audit_time TIMESTAMP,
    audit_remark VARCHAR(500),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 验机任务表
CREATE TABLE IF NOT EXISTS inspection_task (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    apply_id BIGINT NOT NULL,
    goods_id BIGINT NOT NULL,
    shop_id BIGINT NOT NULL,
    inspector_id BIGINT,
    task_status INT DEFAULT 0 COMMENT '状态: 0-待接单 1-已接单 2-已预约 3-验机中 4-已完成 5-已取消',
    plan_time TIMESTAMP,
    accept_time TIMESTAMP,
    start_time TIMESTAMP,
    finish_time TIMESTAMP,
    contact_name VARCHAR(50),
    contact_phone VARCHAR(20),
    address VARCHAR(255),
    remark VARCHAR(500),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 验机报告表
CREATE TABLE IF NOT EXISTS inspection_report (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    task_id BIGINT NOT NULL,
    apply_id BIGINT NOT NULL,
    goods_id BIGINT NOT NULL,
    inspector_id BIGINT NOT NULL,
    report_no VARCHAR(50) NOT NULL UNIQUE,
    report_content TEXT,
    report_images TEXT,
    report_video_url VARCHAR(500),
    inspection_result INT DEFAULT 1 COMMENT '结果: 1-通过 2-不通过',
    suggestion VARCHAR(500),
    submit_time TIMESTAMP,
    audit_status INT DEFAULT 0 COMMENT '审核状态: 0-待审 1-通过 2-拒绝',
    audit_by BIGINT,
    audit_time TIMESTAMP,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 商品认证表
CREATE TABLE IF NOT EXISTS goods_certification (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    goods_id BIGINT NOT NULL,
    apply_id BIGINT NOT NULL,
    report_id BIGINT NOT NULL,
    certification_type INT NOT NULL,
    certification_label VARCHAR(100),
    status INT DEFAULT 1 COMMENT '状态: 0-失效 1-有效',
    valid_start_time TIMESTAMP,
    valid_end_time TIMESTAMP,
    issued_by BIGINT,
    issued_time TIMESTAMP,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 用户积分表
CREATE TABLE IF NOT EXISTS user_points (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    points INT DEFAULT 0 COMMENT '当前积分',
    total_points INT DEFAULT 0 COMMENT '累计积分',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 积分记录表
CREATE TABLE IF NOT EXISTS points_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    points INT NOT NULL COMMENT '积分变动数量(正数增加，负数减少)',
    biz_type INT COMMENT '业务类型: 1-注册 2-登录 3-签到 4-下单 5-评价 6-分享 7-退款扣除',
    biz_id BIGINT COMMENT '业务ID',
    remark VARCHAR(500),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 用户消息表
CREATE TABLE IF NOT EXISTS user_message (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    title VARCHAR(100),
    content TEXT,
    message_type INT DEFAULT 1 COMMENT '类型: 1-系统消息 2-订单消息 3-优惠活动',
    is_read INT DEFAULT 0 COMMENT '是否已读: 0-未读 1-已读',
    link_type INT COMMENT '链接类型: 1-订单 2-商品 3-优惠券',
    link_id BIGINT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 客服消息表
CREATE TABLE IF NOT EXISTS customer_message (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    from_user_id BIGINT NOT NULL,
    to_user_id BIGINT COMMENT '接收方(商家或客服)',
    message_type INT DEFAULT 1 COMMENT '类型: 1-文本 2-图片 3-语音',
    message_content TEXT NOT NULL,
    is_read INT DEFAULT 0 COMMENT '是否已读: 0-未读 1-已读',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 售后申请表
CREATE TABLE IF NOT EXISTS refund_request (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    order_no VARCHAR(50),
    user_id BIGINT NOT NULL,
    shop_id BIGINT NOT NULL,
    refund_type INT COMMENT '售后类型: 1-退货退款 2-仅退款 3-换货',
    refund_reason VARCHAR(200),
    refund_desc VARCHAR(500),
    refund_amount DECIMAL(10,2),
    images VARCHAR(1000),
    status INT DEFAULT 0 COMMENT '状态: 0-待处理 1-商家同意 2-商家拒绝 3-用户撤消 4-平台仲裁中 5-已退款 6-平台拒绝',
    handle_remark VARCHAR(500),
    handle_time TIMESTAMP,
    admin_id BIGINT,
    admin_remark VARCHAR(500),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 售后记录表
CREATE TABLE IF NOT EXISTS refund_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    refund_id BIGINT NOT NULL,
    order_id BIGINT NOT NULL,
    operator_type INT COMMENT '操作人类型: 1-用户 2-商家 3-平台',
    operator_id BIGINT,
    action INT COMMENT '操作: 1-申请 2-同意 3-拒绝 4-撤消 5-仲裁',
    remark VARCHAR(500),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 商家账户表
CREATE TABLE IF NOT EXISTS merchant_account (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    shop_id BIGINT NOT NULL,
    balance DECIMAL(10,2) DEFAULT 0 COMMENT '账户余额',
    frozen_amount DECIMAL(10,2) DEFAULT 0 COMMENT '冻结金额',
    total_income DECIMAL(10,2) DEFAULT 0 COMMENT '累计收入',
    total_withdraw DECIMAL(10,2) DEFAULT 0 COMMENT '累计提现',
    status INT DEFAULT 0 COMMENT '状态: 0-正常 1-冻结',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 提现记录表
CREATE TABLE IF NOT EXISTS withdraw_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    shop_id BIGINT NOT NULL,
    amount DECIMAL(10,2) NOT NULL COMMENT '提现金额',
    fee DECIMAL(10,2) DEFAULT 0 COMMENT '手续费',
    actual_amount DECIMAL(10,2) NOT NULL COMMENT '到账金额',
    bank_name VARCHAR(100),
    bank_account VARCHAR(50),
    account_name VARCHAR(50),
    status INT DEFAULT 0 COMMENT '状态: 0-待审核 1-审核通过 2-审核拒绝 3-已打款 4-打款失败',
    remark VARCHAR(500),
    handle_time TIMESTAMP,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 账户流水表
CREATE TABLE IF NOT EXISTS account_flow (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    shop_id BIGINT NOT NULL,
    flow_type INT COMMENT '流水类型: 1-收入 2-支出(提现)',
    biz_type INT COMMENT '业务类型: 1-订单收入 2-退款 3-提现 4-服务费',
    order_id BIGINT,
    withdraw_id BIGINT,
    amount DECIMAL(10,2) NOT NULL,
    remark VARCHAR(500),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 结算记录表
CREATE TABLE IF NOT EXISTS settle_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    shop_id BIGINT NOT NULL,
    period VARCHAR(20) COMMENT '结算周期',
    order_count INT DEFAULT 0 COMMENT '订单数',
    order_amount DECIMAL(10,2) DEFAULT 0 COMMENT '订单金额',
    refund_amount DECIMAL(10,2) DEFAULT 0 COMMENT '退款金额',
    fee_rate DECIMAL(5,4) DEFAULT 0.0100 COMMENT '服务费比例',
    fee_amount DECIMAL(10,2) DEFAULT 0 COMMENT '服务费',
    settle_amount DECIMAL(10,2) DEFAULT 0 COMMENT '结算金额',
    status INT DEFAULT 0 COMMENT '状态: 0-待结算 1-已结算 2-已打款',
    settle_time TIMESTAMP,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 秒杀活动表
CREATE TABLE IF NOT EXISTS seckill_activity (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    activity_name VARCHAR(100) NOT NULL,
    goods_id BIGINT NOT NULL,
    seckill_price DECIMAL(10,2) NOT NULL,
    original_price DECIMAL(10,2),
    stock INT DEFAULT 0,
    sold_count INT DEFAULT 0,
    limit_per_user INT DEFAULT 1,
    start_time TIMESTAMP NOT NULL,
    end_time TIMESTAMP NOT NULL,
    status INT DEFAULT 0,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 拼团活动表
CREATE TABLE IF NOT EXISTS group_buy_activity (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    activity_name VARCHAR(100) NOT NULL,
    goods_id BIGINT NOT NULL,
    group_price DECIMAL(10,2) NOT NULL,
    original_price DECIMAL(10,2),
    required_count INT DEFAULT 2,
    limit_per_user INT DEFAULT 1,
    expire_hours INT DEFAULT 24,
    start_time TIMESTAMP NOT NULL,
    end_time TIMESTAMP NOT NULL,
    status INT DEFAULT 0,
    description VARCHAR(500),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 积分商品表
CREATE TABLE IF NOT EXISTS points_goods (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    goods_name VARCHAR(200) NOT NULL,
    goods_desc TEXT,
    cover_image VARCHAR(500),
    images TEXT,
    points_price INT NOT NULL,
    price DECIMAL(10,2),
    stock INT DEFAULT 0,
    exchange_count INT DEFAULT 0,
    limit_per_user INT DEFAULT 1,
    start_time TIMESTAMP,
    end_time TIMESTAMP,
    status INT DEFAULT 0,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- Home page decoration modules for mini-program acceptance testing.
CREATE TABLE IF NOT EXISTS home_module (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    module_code VARCHAR(80) NOT NULL,
    module_type VARCHAR(40) NOT NULL,
    title VARCHAR(120),
    sub_title VARCHAR(255),
    content_json TEXT NOT NULL,
    sort INT DEFAULT 100,
    status INT DEFAULT 1,
    start_time TIMESTAMP,
    end_time TIMESTAMP,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0,
    UNIQUE (module_code)
);
