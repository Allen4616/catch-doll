-- 初始数据

-- 初始化管理员账号 (密码: admin123，BCrypt 加密)
INSERT INTO sys_user (username, password, nickname, user_type, status) VALUES
('admin', '$2a$10$Bi9C.ypdhefr1/1voEpt7e1WMTR6tbutqgud8NbN4GRw6NmeZd0zW', '管理员', 3, 1);

-- 初始化商品分类
INSERT INTO goods_category (id, parent_id, name, icon, sort, status) VALUES
(1, 0, '游艺整机', '/static/category-arcade.png', 1, 1),
(2, 1, '娃娃机/礼品机类', '/static/category-arcade.png', 1, 1),
(3, 2, '标准抓娃娃机', '/static/category-arcade.png', 1, 1),
(4, 2, '剪刀机/切割机', '/static/category-arcade.png', 2, 1),
(5, 2, '扭蛋机/售卡机', '/static/category-arcade.png', 3, 1),
(6, 2, '自动售货/盲盒机', '/static/category-arcade.png', 4, 1),
(7, 1, '捕鱼机/大型机台', '/static/category-arcade.png', 2, 1),
(8, 7, '4/6/8人位捕鱼机', '/static/category-arcade.png', 1, 1),
(9, 7, '立式平板捕鱼机', '/static/category-arcade.png', 2, 1),
(10, 7, '模拟赛车/摩托车', '/static/category-arcade.png', 3, 1),
(11, 7, 'VR/射击/跳舞机', '/static/category-arcade.png', 4, 1),
(12, 1, '儿童/亲子类', '/static/category-arcade.png', 3, 1),
(13, 12, '视频摇摇车', '/static/category-arcade.png', 1, 1),
(14, 12, '互动打地鼠/滚珠机', '/static/category-arcade.png', 2, 1),
(15, 12, '室内小型投篮机', '/static/category-arcade.png', 3, 1),
(16, 0, '核心电控', '/static/category-control.png', 2, 1),
(17, 16, '主板/程序系统', '/static/category-control.png', 1, 1),
(18, 17, '娃娃机主板(冠兴/飞络等)', '/static/category-control.png', 1, 1),
(19, 17, '捕鱼机程序/解密卡/IC卡', '/static/category-control.png', 2, 1),
(20, 17, '游戏数据卡/加密狗', '/static/category-control.png', 3, 1),
(21, 16, '控制/驱动电路', '/static/category-control.png', 2, 1),
(22, 21, 'I/O板/信号转换板', '/static/category-control.png', 1, 1),
(23, 21, '功放/音频处理模块', '/static/category-control.png', 2, 1),
(24, 21, '驱动芯片/电机控制模块', '/static/category-control.png', 3, 1),
(25, 0, '机械结构', '/static/category-mechanic.png', 3, 1),
(26, 25, '抓取系统(天车)', '/static/category-mechanic.png', 1, 1),
(27, 26, '天车总成(标准/高速/静音)', '/static/category-mechanic.png', 1, 1),
(28, 26, '爪子/线圈(大/中/小/特大)', '/static/category-mechanic.png', 2, 1),
(29, 26, '传动皮带/齿轮/不锈钢绳', '/static/category-mechanic.png', 3, 1),
(30, 25, '操控外设', '/static/category-mechanic.png', 2, 1),
(31, 30, '专业摇杆(三和款/通用型)', '/static/category-mechanic.png', 1, 1),
(32, 30, '带灯按钮/彩色按钮', '/static/category-mechanic.png', 2, 1),
(33, 30, '投币器/纸币器/扫码支付盒', '/static/category-mechanic.png', 3, 1),
(34, 0, '二手/回收', '/static/category-used.png', 4, 1),
(35, 34, '二手整机', '/static/category-used.png', 1, 1),
(36, 35, '二手娃娃机(9成新/翻新)', '/static/category-used.png', 1, 1),
(37, 35, '二手大型机台/机壳框架', '/static/category-used.png', 2, 1),
(38, 34, '拆机配件', '/static/category-used.png', 2, 1),
(39, 38, '原装拆机主板/显示屏', '/static/category-used.png', 1, 1),
(40, 38, '二手天车/电机/电源', '/static/category-used.png', 2, 1),
(41, 0, '耗材/环境', '/static/category-supply.png', 5, 1),
(42, 41, '礼品/代币', '/static/category-supply.png', 1, 1),
(43, 42, '填充公仔/正版授权玩偶', '/static/category-supply.png', 1, 1),
(44, 42, '盲盒礼品/动漫周边', '/static/category-supply.png', 2, 1),
(45, 42, '游戏代币(防伪/通用)', '/static/category-supply.png', 3, 1),
(46, 41, '电源/外观', '/static/category-supply.png', 2, 1),
(47, 46, '专用大功率电源(110/220V)', '/static/category-supply.png', 1, 1),
(48, 46, 'LED炫彩灯条/吸塑灯箱', '/static/category-supply.png', 2, 1),
(49, 46, '机身装饰贴纸/铝材框架', '/static/category-supply.png', 3, 1);

-- 初始化轮播图
INSERT INTO banner (title, image_url, link_url, sort, status) VALUES ('抓娃娃机促销', 'https://picsum.photos/750/350?random=1', '/goods/1', 1, 1);
INSERT INTO banner (title, image_url, link_url, sort, status) VALUES ('配件专场', 'https://picsum.photos/750/350?random=2', '/category/2', 2, 1);
INSERT INTO banner (title, image_url, link_url, sort, status) VALUES ('二手设备特惠', 'https://picsum.photos/750/350?random=3', '/category/3', 3, 1);

-- 初始化公告
INSERT INTO notice (title, content, status) VALUES ('欢迎使用抓娃娃商城平台', '平台联营模式，欢迎各位商家入驻！', 1);
INSERT INTO notice (title, content, status) VALUES ('清明节促销活动', '清明节期间全场8折优惠，详情请联系商家。', 1);

-- 初始化优惠券
INSERT INTO coupon (coupon_name, coupon_type, coupon_value, min_amount, total_count, remain_count, start_time, end_time, status) VALUES
('新人专享券', 1, 50.00, 100.00, 1000, 990, '2026-01-01 00:00:00', '2027-12-31 23:59:59', 1);
INSERT INTO coupon (coupon_name, coupon_type, coupon_value, min_amount, total_count, remain_count, start_time, end_time, status) VALUES
('满200减20', 1, 20.00, 200.00, 500, 480, '2026-01-01 00:00:00', '2027-12-31 23:59:59', 1);
INSERT INTO coupon (coupon_name, coupon_type, coupon_value, min_amount, total_count, remain_count, start_time, end_time, status) VALUES
('无门槛10元', 1, 10.00, 0.00, 200, 195, '2026-01-01 00:00:00', '2027-12-31 23:59:59', 1);

-- 初始化商家
INSERT INTO shop_info (user_id, shop_name, shop_logo, shop_desc, contact_phone, audit_status) VALUES
(1, '抓娃娃达人店', 'https://picsum.photos/100/100?random=10', '专业娃娃机供应商', '13800138000', 1);

-- 初始化商品
INSERT INTO goods (shop_id, category_id, goods_name, goods_desc, cover_image, images, price, stock, sales, status, goods_type, condition_grade, warranty_days) VALUES
(1, 11, '娃娃机-豪华版', '商用家用两用娃娃机，抓取率高', 'https://picsum.photos/300/300?random=20', 'https://picsum.photos/300/300?random=21,https://picsum.photos/300/300?random=22', 2888.00, 50, 120, 1, 1, '99新', 365);

INSERT INTO goods (shop_id, category_id, goods_name, goods_desc, cover_image, images, price, stock, sales, status, goods_type, condition_grade, warranty_days) VALUES
(1, 12, '礼品机-标准版', '适合抓取公仔玩具', 'https://picsum.photos/300/300?random=30', 'https://picsum.photos/300/300?random=31', 1888.00, 30, 80, 1, 1, '95新', 180);

INSERT INTO goods (shop_id, category_id, goods_name, goods_desc, cover_image, images, price, stock, sales, status, goods_type, condition_grade, warranty_days) VALUES
(1, 21, '娃娃机主板', '原装娃娃机控制主板', 'https://picsum.photos/300/300?random=40', 'https://picsum.photos/300/300?random=41', 450.00, 100, 250, 1, 2, '95新', 90);

INSERT INTO goods (shop_id, category_id, goods_name, goods_desc, cover_image, images, price, stock, sales, status, goods_type, condition_grade, warranty_days) VALUES
(1, 31, '二手娃娃机-9成新', '9成新娃娃机，功能正常', 'https://picsum.photos/300/300?random=50', 'https://picsum.photos/300/300?random=51', 1200.00, 5, 30, 1, 2, '9成新', 30);

-- 分类页演示商品：每个叶子分类至少 10 个在售商品，便于小程序分类页和搜索页完整验收。
INSERT INTO goods (
    shop_id,
    category_id,
    goods_name,
    goods_desc,
    cover_image,
    images,
    price,
    stock,
    sales,
    status,
    goods_type,
    condition_grade,
    warranty_days,
    brand,
    model,
    province,
    city
)
SELECT
    1,
    c.id,
    CONCAT(c.name, '精选款', seed.seq),
    CONCAT('适用于', c.name, '场景的现货商品，支持平台交易、物流发货和售后质保。'),
    CASE
        WHEN c.id BETWEEN 3 AND 15 THEN '/static/goods-arcade.png'
        WHEN c.id BETWEEN 18 AND 24 THEN '/static/goods-control.png'
        WHEN c.id BETWEEN 27 AND 33 THEN '/static/goods-mechanic.png'
        WHEN c.id BETWEEN 36 AND 40 THEN '/static/goods-used.png'
        WHEN c.id BETWEEN 43 AND 45 THEN '/static/goods-gift.png'
        WHEN c.id BETWEEN 47 AND 49 THEN '/static/goods-light.png'
        ELSE '/static/goods-supply.png'
    END,
    CASE
        WHEN c.id BETWEEN 3 AND 15 THEN '/static/goods-arcade.png,/static/goods-mechanic.png'
        WHEN c.id BETWEEN 18 AND 24 THEN '/static/goods-control.png,/static/goods-mechanic.png'
        WHEN c.id BETWEEN 27 AND 33 THEN '/static/goods-mechanic.png,/static/goods-control.png'
        WHEN c.id BETWEEN 36 AND 40 THEN '/static/goods-used.png,/static/goods-arcade.png'
        WHEN c.id BETWEEN 43 AND 45 THEN '/static/goods-gift.png,/static/goods-supply.png'
        WHEN c.id BETWEEN 47 AND 49 THEN '/static/goods-light.png,/static/goods-supply.png'
        ELSE '/static/goods-supply.png,/static/goods-gift.png'
    END,
    CAST(128 + c.id * 11 + seed.seq * 37 AS DECIMAL(10, 2)),
    20 + seed.seq * 6,
    12 + c.sort * 9 + seed.seq * 5,
    1,
    CASE
        WHEN c.id BETWEEN 36 AND 40 THEN 3
        WHEN c.id BETWEEN 18 AND 24 OR c.id BETWEEN 27 AND 33 OR c.id BETWEEN 43 AND 49 THEN 2
        ELSE 1
    END,
    CASE WHEN c.id BETWEEN 36 AND 40 THEN '9成新' ELSE '99新' END,
    CASE WHEN c.id BETWEEN 36 AND 40 THEN 30 ELSE 180 END,
    CASE
        WHEN MOD(c.id + seed.seq, 4) = 0 THEN '深粮多喜'
        WHEN MOD(c.id + seed.seq, 4) = 1 THEN '星辰游艺'
        WHEN MOD(c.id + seed.seq, 4) = 2 THEN '冠兴'
        ELSE '通用优选'
    END,
    CONCAT('CD-', c.id, '-', seed.seq),
    CASE WHEN MOD(seed.seq, 3) = 0 THEN '广东省' WHEN MOD(seed.seq, 3) = 1 THEN '浙江省' ELSE '江苏省' END,
    CASE WHEN MOD(seed.seq, 3) = 0 THEN '广州市' WHEN MOD(seed.seq, 3) = 1 THEN '杭州市' ELSE '苏州市' END
FROM goods_category c
CROSS JOIN (
    SELECT 1 AS seq UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4 UNION ALL SELECT 5
    UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9 UNION ALL SELECT 10
    UNION ALL SELECT 11 UNION ALL SELECT 12
) seed
LEFT JOIN goods_category child ON child.parent_id = c.id AND child.deleted = 0 AND child.status = 1
WHERE c.deleted = 0
  AND c.status = 1
  AND child.id IS NULL;

-- Default mini-program home decoration modules.
INSERT INTO home_module (module_code, module_type, title, sub_title, content_json, sort, status)
VALUES
('default-hero', 'HERO', '深粮多喜商城', '游艺设备、配件和服务一站采购', '{"badge":"正品保障"}', 10, 1),
('default-notice', 'NOTICE', '验收测试公告', '本地验收环境已启用', '{"text":"欢迎使用验收测试环境，商品、分类、订单链路均可测试。"}', 20, 1),
('default-search', 'SEARCH_BAR', '商品搜索', '快速查找设备与配件', '{"placeholder":"搜索商品、分类","buttonText":"搜索"}', 30, 1),
('default-category', 'CATEGORY_NAV', '常用分类', '按设备、配件、耗材快速浏览', '{"items":[{"name":"游艺整机","categoryId":1,"iconUrl":"/static/category-arcade.png"},{"name":"核心电控","categoryId":16,"iconUrl":"/static/category-control.png"},{"name":"机械结构","categoryId":25,"iconUrl":"/static/category-mechanic.png"},{"name":"二手回收","categoryId":34,"iconUrl":"/static/category-used.png"}]}', 40, 1),
('default-goods-grid', 'GOODS_GRID', '推荐商品', '价格、库存、运费状态一屏可查', '{"limit":12}', 50, 1);
