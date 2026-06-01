const express = require('express');
const cors = require('cors');
const path = require('path');

const app = express();
app.use(cors());
app.use(express.json());
app.use('/static', express.static(path.join(__dirname, 'static')));

// 模拟数据
const mockData = {
  users: [
    { id: 1, username: 'admin', nickname: '管理员', userType: 3, status: 1, password: '123456' }
  ],
  categories: [
    { id: 1, parentId: 0, name: '游艺整机', icon: '/static/category-preview-grid.png', sort: 1, status: 1 },
    { id: 2, parentId: 1, name: '娃娃机/礼品机类', icon: '/static/category-preview-grid.png', sort: 1, status: 1 },
    { id: 3, parentId: 2, name: '标准抓娃娃机', icon: '/static/category-preview-grid.png', sort: 1, status: 1 },
    { id: 4, parentId: 2, name: '剪刀机/切割机', icon: '/static/category-preview-grid.png', sort: 2, status: 1 },
    { id: 5, parentId: 2, name: '扭蛋机/售卡机', icon: '/static/category-preview-grid.png', sort: 3, status: 1 },
    { id: 6, parentId: 2, name: '自动售货/盲盒机', icon: '/static/category-preview-grid.png', sort: 4, status: 1 },
    { id: 7, parentId: 1, name: '捕鱼机/大型机台', icon: '/static/category-preview-grid.png', sort: 2, status: 1 },
    { id: 8, parentId: 7, name: '4/6/8人位捕鱼机', icon: '/static/category-preview-grid.png', sort: 1, status: 1 },
    { id: 9, parentId: 7, name: '立式平板捕鱼机', icon: '/static/category-preview-grid.png', sort: 2, status: 1 },
    { id: 10, parentId: 7, name: '模拟赛车/摩托车', icon: '/static/category-preview-grid.png', sort: 3, status: 1 },
    { id: 11, parentId: 7, name: 'VR/射击/跳舞机', icon: '/static/category-preview-grid.png', sort: 4, status: 1 },
    { id: 12, parentId: 1, name: '儿童/亲子类', icon: '/static/category-preview-grid.png', sort: 3, status: 1 },
    { id: 13, parentId: 12, name: '视频摇摇车', icon: '/static/category-preview-grid.png', sort: 1, status: 1 },
    { id: 14, parentId: 12, name: '互动打地鼠/滚珠机', icon: '/static/category-preview-grid.png', sort: 2, status: 1 },
    { id: 15, parentId: 12, name: '室内小型投篮机', icon: '/static/category-preview-grid.png', sort: 3, status: 1 },
    { id: 16, parentId: 0, name: '核心电控', icon: '/static/category-preview-grid.png', sort: 2, status: 1 },
    { id: 17, parentId: 16, name: '主板/程序系统', icon: '/static/category-preview-grid.png', sort: 1, status: 1 },
    { id: 18, parentId: 17, name: '娃娃机主板(冠兴/飞络等)', icon: '/static/category-preview-grid.png', sort: 1, status: 1 },
    { id: 19, parentId: 17, name: '捕鱼机程序/解密卡/IC卡', icon: '/static/category-preview-grid.png', sort: 2, status: 1 },
    { id: 20, parentId: 17, name: '游戏数据卡/加密狗', icon: '/static/category-preview-grid.png', sort: 3, status: 1 },
    { id: 21, parentId: 16, name: '控制/驱动电路', icon: '/static/category-preview-grid.png', sort: 2, status: 1 },
    { id: 22, parentId: 21, name: 'I/O板/信号转换板', icon: '/static/category-preview-grid.png', sort: 1, status: 1 },
    { id: 23, parentId: 21, name: '功放/音频处理模块', icon: '/static/category-preview-grid.png', sort: 2, status: 1 },
    { id: 24, parentId: 21, name: '驱动芯片/电机控制模块', icon: '/static/category-preview-grid.png', sort: 3, status: 1 },
    { id: 25, parentId: 0, name: '机械结构', icon: '/static/category-preview-grid.png', sort: 3, status: 1 },
    { id: 26, parentId: 25, name: '抓取系统(天车)', icon: '/static/category-preview-grid.png', sort: 1, status: 1 },
    { id: 27, parentId: 26, name: '天车总成(标准/高速/静音)', icon: '/static/category-preview-grid.png', sort: 1, status: 1 },
    { id: 28, parentId: 26, name: '爪子/线圈(大/中/小/特大)', icon: '/static/category-preview-grid.png', sort: 2, status: 1 },
    { id: 29, parentId: 26, name: '传动皮带/齿轮/不锈钢绳', icon: '/static/category-preview-grid.png', sort: 3, status: 1 },
    { id: 30, parentId: 25, name: '操控外设', icon: '/static/category-preview-grid.png', sort: 2, status: 1 },
    { id: 31, parentId: 30, name: '专业摇杆(三和款/通用型)', icon: '/static/category-preview-grid.png', sort: 1, status: 1 },
    { id: 32, parentId: 30, name: '带灯按钮/彩色按钮', icon: '/static/category-preview-grid.png', sort: 2, status: 1 },
    { id: 33, parentId: 30, name: '投币器/纸币器/扫码支付盒', icon: '/static/category-preview-grid.png', sort: 3, status: 1 },
    { id: 34, parentId: 0, name: '二手/回收', icon: '/static/category-preview-grid.png', sort: 4, status: 1 },
    { id: 35, parentId: 34, name: '二手整机', icon: '/static/category-preview-grid.png', sort: 1, status: 1 },
    { id: 36, parentId: 35, name: '二手娃娃机(9成新/翻新)', icon: '/static/category-preview-grid.png', sort: 1, status: 1 },
    { id: 37, parentId: 35, name: '二手大型机台/机壳框架', icon: '/static/category-preview-grid.png', sort: 2, status: 1 },
    { id: 38, parentId: 34, name: '拆机配件', icon: '/static/category-preview-grid.png', sort: 2, status: 1 },
    { id: 39, parentId: 38, name: '原装拆机主板/显示屏', icon: '/static/category-preview-grid.png', sort: 1, status: 1 },
    { id: 40, parentId: 38, name: '二手天车/电机/电源', icon: '/static/category-preview-grid.png', sort: 2, status: 1 },
    { id: 41, parentId: 0, name: '耗材/环境', icon: '/static/category-preview-grid.png', sort: 5, status: 1 },
    { id: 42, parentId: 41, name: '礼品/代币', icon: '/static/category-preview-grid.png', sort: 1, status: 1 },
    { id: 43, parentId: 42, name: '填充公仔/正版授权玩偶', icon: '/static/category-preview-grid.png', sort: 1, status: 1 },
    { id: 44, parentId: 42, name: '盲盒礼品/动漫周边', icon: '/static/category-preview-grid.png', sort: 2, status: 1 },
    { id: 45, parentId: 42, name: '游戏代币(防伪/通用)', icon: '/static/category-preview-grid.png', sort: 3, status: 1 },
    { id: 46, parentId: 41, name: '电源/外观', icon: '/static/category-preview-grid.png', sort: 2, status: 1 },
    { id: 47, parentId: 46, name: '专用大功率电源(110/220V)', icon: '/static/category-preview-grid.png', sort: 1, status: 1 },
    { id: 48, parentId: 46, name: 'LED炫彩灯条/吸塑灯箱', icon: '/static/category-preview-grid.png', sort: 2, status: 1 },
    { id: 49, parentId: 46, name: '机身装饰贴纸/铝材框架', icon: '/static/category-preview-grid.png', sort: 3, status: 1 }
  ],
  goods: [],
  shops: [],
  orders: [],
  banners: [
    { id: 1, title: '抓娃娃机促销', imageUrl: 'https://picsum.photos/750/350?random=1', sort: 1, status: 1 },
    { id: 2, title: '配件专场', imageUrl: 'https://picsum.photos/750/350?random=2', sort: 2, status: 1 },
    { id: 3, title: '二手设备特惠', imageUrl: 'https://picsum.photos/750/350?random=3', sort: 3, status: 1 }
  ],
  notices: [
    { id: 1, title: '欢迎使用抓娃娃商城平台', content: '平台联营模式，欢迎各位商家入驻！', status: 1 },
    { id: 2, title: '清明节促销活动', content: '清明节期间全场8折优惠', status: 1 }
  ],
  coupons: [
    { id: 1, couponName: '新用户专享券', couponType: 1, couponValue: 50, minAmount: 200, totalCount: 100, remainCount: 80, startTime: '2026-01-01', endTime: '2026-12-31', status: 1 },
    { id: 2, couponName: '满100减10', couponType: 1, couponValue: 10, minAmount: 100, totalCount: 200, remainCount: 150, startTime: '2026-01-01', endTime: '2026-12-31', status: 1 }
  ],
  certifications: [
    { id: 1, userId: 2, username: 'merchant01', companyName: '抓娃娃达人店', contactName: '张三', contactPhone: '13800138000', status: 0, inspectorId: null, inspectorName: '', createTime: '2026-04-01 10:00:00' }
  ],
  inspectionReports: [
    { id: 1, applyId: 1, result: 'PASS', summary: '资料齐全，设备图片清晰，可通过认证', createTime: '2026-04-02 11:00:00' }
  ],
  publicTransfers: [
    { id: 1, orderId: 1001, orderNo: 'PT202604210001', payerName: '测试商户', amount: 1999.00, approved: 0, remark: '', createTime: '2026-04-03 09:30:00' }
  ],
  freightTemplates: [
    { id: 1, templateName: '默认模板', chargeType: 1, pricingType: 1, firstWeight: 1, firstFee: 8, additionalWeight: 1, additionalFee: 2, status: 1, createTime: '2026-04-01 08:00:00' }
  ],
  freightRules: [
    { id: 1, templateId: 1, region: '全国', firstWeight: 1, firstFee: 8, additionalWeight: 1, additionalFee: 2 }
  ]
};

// 初始化商品数据
for (let i = 1; i <= 20; i++) {
  mockData.goods.push({
    id: i,
    shopId: 1,
    categoryId: i <= 10 ? 11 : 21,
    goodsName: `商品${i} - ${i <= 10 ? '娃娃机' : '配件'}`,
    goodsDesc: '这是商品的详细描述',
    coverImage: `https://picsum.photos/300/300?random=${i}`,
    images: '',
    price: (Math.random() * 1000 + 100).toFixed(2),
    stock: Math.floor(Math.random() * 100),
    salesCount: Math.floor(Math.random() * 500),
    status: 1,
    goodsType: i <= 15 ? 1 : 2,
    createTime: new Date().toISOString()
  });
}

// 用户登录
app.post('/api/user/login', (req, res) => {
  const { username, password } = req.body;
  const user = mockData.users.find(u => u.username === username && u.password === password);
  if (user) {
    res.json({
      code: 200,
      message: 'success',
      data: {
        user: { id: user.id, username: user.username, nickname: user.nickname, userType: user.userType },
        token: 'mock-token-' + user.id
      }
    });
  } else {
    res.json({ code: 400, message: '用户名或密码错误' });
  }
});

// 用户列表
app.get('/api/user/list', (req, res) => {
  res.json({
    code: 200,
    message: 'success',
    data: { records: mockData.users, total: mockData.users.length }
  });
});

app.get('/api/user/detail', (req, res) => {
  const user = mockData.users.find(item => item.id === parseInt(req.query.id));
  res.json({ code: 200, message: 'success', data: user || null });
});

// 分类列表
app.get('/api/category/list', (req, res) => {
  res.json({ code: 200, message: 'success', data: mockData.categories });
});

// 分类树形
app.get('/api/category/tree', (req, res) => {
  const buildTree = (parentId) => mockData.categories
    .filter(c => c.parentId === parentId)
    .sort((a, b) => (a.sort || 0) - (b.sort || 0))
    .map(parent => ({
      ...parent,
      children: buildTree(parent.id)
    }));
  const tree = buildTree(0);
  res.json({ code: 200, message: 'success', data: tree });
});

// 商品列表
app.get('/api/goods/list', (req, res) => {
  const { page = 1, size = 10, status, categoryId } = req.query;
  let list = [...mockData.goods];
  if (status) list = list.filter(g => g.status === parseInt(status));
  if (categoryId) list = list.filter(g => g.categoryId === parseInt(categoryId));
  const start = (page - 1) * size;
  res.json({
    code: 200,
    message: 'success',
    data: { records: list.slice(start, start + parseInt(size)), total: list.length }
  });
});

// 商品详情
app.get('/api/goods/detail', (req, res) => {
  const goods = mockData.goods.find(g => g.id === parseInt(req.query.id));
  res.json({ code: 200, message: 'success', data: goods });
});

// 添加商品
app.post('/api/goods/add', (req, res) => {
  const newGoods = { ...req.body, id: mockData.goods.length + 1, createTime: new Date().toISOString() };
  mockData.goods.push(newGoods);
  res.json({ code: 200, message: 'success' });
});

// 更新商品
app.put('/api/goods/update', (req, res) => {
  const idx = mockData.goods.findIndex(g => g.id === req.body.id);
  if (idx >= 0) mockData.goods[idx] = { ...mockData.goods[idx], ...req.body };
  res.json({ code: 200, message: 'success' });
});

// 删除商品
app.delete('/api/goods/delete', (req, res) => {
  mockData.goods = mockData.goods.filter(g => g.id !== parseInt(req.query.id));
  res.json({ code: 200, message: 'success' });
});

// 商品状态更新
app.put('/api/goods/status', (req, res) => {
  const idx = mockData.goods.findIndex(g => g.id === req.body.id);
  if (idx >= 0) mockData.goods[idx].status = req.body.status;
  res.json({ code: 200, message: 'success' });
});

// 商家列表
app.get('/api/shop/list', (req, res) => {
  res.json({ code: 200, message: 'success', data: { records: mockData.shops, total: mockData.shops.length } });
});

// 商家审核
app.put('/api/shop/audit', (req, res) => {
  res.json({ code: 200, message: 'success' });
});

// 订单列表
app.get('/api/order/list', (req, res) => {
  res.json({ code: 200, message: 'success', data: { records: mockData.orders, total: mockData.orders.length } });
});

app.get('/api/order/detail', (req, res) => {
  const order = mockData.orders.find(item => item.id === parseInt(req.query.id));
  res.json({ code: 200, message: 'success', data: order || null });
});

// 轮播图列表
app.get('/api/banner/list', (req, res) => {
  res.json({ code: 200, message: 'success', data: { records: mockData.banners, total: mockData.banners.length } });
});

// 添加轮播图
app.post('/api/banner/add', (req, res) => {
  const newBanner = { ...req.body, id: mockData.banners.length + 1, createTime: new Date().toISOString() };
  mockData.banners.push(newBanner);
  res.json({ code: 200, message: 'success' });
});

// 更新轮播图
app.put('/api/banner/update', (req, res) => {
  const idx = mockData.banners.findIndex(b => b.id === req.body.id);
  if (idx >= 0) mockData.banners[idx] = { ...mockData.banners[idx], ...req.body };
  res.json({ code: 200, message: 'success' });
});

// 删除轮播图
app.delete('/api/banner/delete', (req, res) => {
  mockData.banners = mockData.banners.filter(b => b.id !== parseInt(req.query.id));
  res.json({ code: 200, message: 'success' });
});

// 公告列表
app.get('/api/notice/list', (req, res) => {
  res.json({ code: 200, message: 'success', data: { records: mockData.notices, total: mockData.notices.length } });
});

// 添加公告
app.post('/api/notice/add', (req, res) => {
  const newNotice = { ...req.body, id: mockData.notices.length + 1, createTime: new Date().toISOString() };
  mockData.notices.push(newNotice);
  res.json({ code: 200, message: 'success' });
});

// 更新公告
app.put('/api/notice/update', (req, res) => {
  const idx = mockData.notices.findIndex(n => n.id === req.body.id);
  if (idx >= 0) mockData.notices[idx] = { ...mockData.notices[idx], ...req.body };
  res.json({ code: 200, message: 'success' });
});

// 删除公告
app.delete('/api/notice/delete', (req, res) => {
  mockData.notices = mockData.notices.filter(n => n.id !== parseInt(req.query.id));
  res.json({ code: 200, message: 'success' });
});

// 优惠券列表
app.get('/api/coupon/list', (req, res) => {
  res.json({ code: 200, message: 'success', data: { records: mockData.coupons, total: mockData.coupons.length } });
});

// 添加优惠券
app.post('/api/coupon/add', (req, res) => {
  const newCoupon = { ...req.body, id: mockData.coupons.length + 1, createTime: new Date().toISOString() };
  mockData.coupons.push(newCoupon);
  res.json({ code: 200, message: 'success' });
});

// 更新优惠券
app.put('/api/coupon/update', (req, res) => {
  const idx = mockData.coupons.findIndex(c => c.id === req.body.id);
  if (idx >= 0) mockData.coupons[idx] = { ...mockData.coupons[idx], ...req.body };
  res.json({ code: 200, message: 'success' });
});

// 删除优惠券
app.delete('/api/coupon/delete', (req, res) => {
  mockData.coupons = mockData.coupons.filter(c => c.id !== parseInt(req.query.id));
  res.json({ code: 200, message: 'success' });
});

// 推荐商品
app.get('/api/goods/recommend', (req, res) => {
  res.json({ code: 200, message: 'success', data: mockData.goods.slice(0, 6) });
});

app.get('/api/cert/apply/list', (req, res) => {
  res.json({ code: 200, message: 'success', data: { records: mockData.certifications, total: mockData.certifications.length } });
});

app.get('/api/cert/apply/detail', (req, res) => {
  const record = mockData.certifications.find(item => item.id === parseInt(req.query.id));
  res.json({ code: 200, message: 'success', data: record || null });
});

app.put('/api/cert/apply/assign', (req, res) => {
  const id = parseInt(req.query.id);
  const record = mockData.certifications.find(item => item.id === id);
  if (record) {
    record.inspectorId = req.body.inspectorId ?? 1;
    record.inspectorName = req.body.inspectorName ?? '系统测试员';
  }
  res.json({ code: 200, message: 'success' });
});

app.put('/api/cert/apply/audit', (req, res) => {
  const id = parseInt(req.query.id);
  const record = mockData.certifications.find(item => item.id === id);
  if (record) {
    record.status = req.body.status ?? 1;
    record.auditRemark = req.body.auditRemark ?? '';
  }
  res.json({ code: 200, message: 'success' });
});

app.get('/api/cert/report/detail', (req, res) => {
  const report = mockData.inspectionReports.find(item => item.applyId === parseInt(req.query.applyId));
  res.json({ code: 200, message: 'success', data: report || null });
});

app.get('/api/order/public-transfer/list', (req, res) => {
  res.json({ code: 200, message: 'success', data: { records: mockData.publicTransfers, total: mockData.publicTransfers.length } });
});

app.put('/api/order/public-transfer/audit', (req, res) => {
  const record = mockData.publicTransfers.find(item => item.id === parseInt(req.query.recordId));
  if (record) {
    record.approved = req.query.approved === 'true' ? 1 : 2;
    record.remark = req.query.remark || '';
  }
  res.json({ code: 200, message: 'success' });
});

app.get('/api/freight/template/list', (req, res) => {
  res.json({ code: 200, message: 'success', data: { records: mockData.freightTemplates, total: mockData.freightTemplates.length } });
});

app.get('/api/freight/template/detail', (req, res) => {
  const template = mockData.freightTemplates.find(item => item.id === parseInt(req.query.id));
  res.json({ code: 200, message: 'success', data: template || null });
});

app.get('/api/freight/template/rules', (req, res) => {
  const rules = mockData.freightRules.filter(item => item.templateId === parseInt(req.query.templateId));
  res.json({ code: 200, message: 'success', data: rules });
});

app.post('/api/freight/template/create', (req, res) => {
  const template = { ...req.body, id: mockData.freightTemplates.length + 1, createTime: new Date().toISOString() };
  mockData.freightTemplates.push(template);
  res.json({ code: 200, message: 'success' });
});

app.put('/api/freight/template/update', (req, res) => {
  const idx = mockData.freightTemplates.findIndex(item => item.id === req.body.id);
  if (idx >= 0) mockData.freightTemplates[idx] = { ...mockData.freightTemplates[idx], ...req.body };
  res.json({ code: 200, message: 'success' });
});

app.delete('/api/freight/template/delete', (req, res) => {
  mockData.freightTemplates = mockData.freightTemplates.filter(item => item.id !== parseInt(req.query.id));
  mockData.freightRules = mockData.freightRules.filter(item => item.templateId !== parseInt(req.query.id));
  res.json({ code: 200, message: 'success' });
});

const PORT = 8080;
app.listen(PORT, () => {
  console.log(`模拟后端服务已启动: http://localhost:${PORT}`);
});
