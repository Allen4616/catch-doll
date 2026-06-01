# 抓娃娃商城 UI 电商化改造设计方案

## 1. 目标与边界

本方案面向 `catch-doll-admin` 管理后台和 `catch-doll-weixin` 用户端小程序，将当前页面调整为“简单易操作、偏电商风格”的界面体系。

目标：

- 后台从传统表格管理台，调整为电商运营工作台。
- 小程序从基础商品列表，调整为更清晰的商城导购和交易体验。
- 管理员、商家、买家都能更快识别核心任务：商品、订单、售后、对公收款、提现、购物车和支付。

边界：

- 第一期只做视觉和交互层低风险改造。
- 不改接口契约，不改订单状态机，不改权限逻辑，不重构路由。
- 不触碰 `dist/`、`target/`、`node_modules/`。
- 业务闭环开发继续按 `docs/product/iteration-backlog.md` 和 `docs/qa/phase-1-test-cases.md` 执行。

## 2. 当前 UI 风格结论

### 2.1 管理后台

当前后台是典型 Element Plus 默认管理台风格：

- 深色侧边栏。
- 白色顶部栏。
- 灰色内容背景。
- 表格、弹窗、卡片承载主要信息。
- 登录页使用深蓝渐变背景和白色登录卡。

主要问题：

- 品牌识别弱，深蓝、深灰、蓝色按钮、红橙价格色混用。
- 页面更像通用后台，不像电商运营工具。
- 商品、订单、资金、售后等高频任务没有被突出。
- 表格信息层级平，用户需要读很多列才能判断下一步动作。
- 商家端工作台过于简单，缺少“今日经营、待发货、售后、余额”的运营感。
- 小程序页面已有电商雏形，但视觉不统一，商品卡、购买栏、订单卡和个人中心还比较粗糙。

### 2.2 小程序

当前小程序接近早期电商模板：

- 首页有搜索、轮播、分类、推荐商品。
- 商品详情有大图、价格、详情和底部购买栏。
- 购物车有商品、数量、删除、合计、结算。
- 订单列表和个人中心已有基础入口。

主要问题：

- 商品卡只有图片、名称、价格、销量，缺少标签、库存、认证、保障等电商信任信息。
- 商品详情的认证、运费、阶梯价存在，但视觉层级不够清晰。
- 购物车缺少卡片化、选择态、失效态和结算层级。
- 订单状态和按钮层级不统一。
- 个人中心和其它页面色彩不一致。
- 样式分散，未见全局 `app.wxss`，后续维护成本高。

## 3. 电商化设计原则

### 3.1 色彩

采用暖橙红电商主色，保留少量蓝色作为信息提示：

| 用途 | 色值 |
| --- | --- |
| 主色 | `#ff5a1f` |
| 主色深色 | `#e64512` |
| 辅助橙 | `#ff8a3d` |
| 浅主色背景 | `#fff1e8` |
| 页面背景 | `#f6f7fb` |
| 卡片背景 | `#ffffff` |
| 标题 | `#1f2937` |
| 正文 | `#4b5563` |
| 辅助文字 | `#9ca3af` |
| 边框 | `#edf0f5` |
| 成功 | `#16a34a` |
| 待处理/警告 | `#f59e0b` |
| 风险/拒绝 | `#ef4444` |
| 信息 | `#2563eb` |

### 3.2 信息层级

后台页面遵循：

1. 顶部：页面标题、角色、账号、关键操作。
2. 第一屏：待办任务和核心指标。
3. 第二层：状态快捷筛选和搜索筛选。
4. 主体：表格或订单列表。
5. 详情：抽屉承载，不打断列表工作流。

小程序页面遵循：

1. 首页优先导购：搜索、活动、分类、推荐商品。
2. 商品详情优先转化：大图、价格、标题、认证、运费、阶梯价、底部购买栏。
3. 购物车优先结算：商品卡、数量、金额、结算按钮。
4. 订单优先行动：状态、商品、金额、主按钮。
5. 我的优先入口：订单、地址、优惠券、积分、消息、客服。

### 3.3 按钮

后台：

- 主按钮：橙红实心，用于新增、提交、确认发货、确认收款。
- 次按钮：白底描边，用于查看、重置、取消。
- 风险按钮：红色，用于删除、拒绝、退款。
- 行内操作保留 1 到 2 个高频动作，其余动作进入更多操作。

小程序：

- “立即购买 / 去结算”：主色实心，视觉权重最高。
- “加入购物车”：辅助橙色。
- “查看物流 / 删除 / 取消”：描边或灰色文本。
- 每个状态只突出一个主行动，例如待付款只突出“去支付”。

### 3.4 状态

| 状态 | 颜色 | 说明 |
| --- | --- | --- |
| 待付款 | 警告黄 | 提醒用户付款 |
| 待发货 | 主橙 | 后台和商家端履约重点 |
| 待收货 | 信息蓝 | 物流阶段 |
| 已完成 | 成功绿 | 弱化操作 |
| 已取消 | 灰色 | 降低权重 |
| 退款中 | 风险红 | 突出风险 |
| 已退款 | 灰红/灰色 | 风险已结束 |
| 待确认运费 | 警告黄 | 商家/平台待处理 |
| 待确认收款 | 主橙 | 对公转账核心任务 |

## 4. 调整清单

### 4.1 管理后台 admin

- 建立全局视觉变量：主色、背景、卡片、边框、按钮、状态 tag。
- 登录页改成电商运营台风格，减少深蓝科技感。
- 布局从“深色通用后台”调整为“电商运营工作台”，主色统一。
- 工作台第一屏突出核心指标和待处理任务。
- 商品列表增加商品图、商品名、价格、库存、销量、状态的视觉层级。
- 订单列表增加状态快捷筛选、金额强调、订单详情分区。
- 对公转账页突出待确认收款、凭证、金额、确认/拒绝动作。
- 商家工作台突出今日 GMV、待发货、待售后、账户余额。
- 商家订单页突出发货动作和订单状态。
- 商家账户页将余额、冻结、累计收入、累计提现做成指标卡。

### 4.2 小程序 weixin

- 新增全局 `app.wxss`，统一页面背景、卡片、价格、按钮、空状态。
- 首页搜索、轮播、分类、推荐商品统一卡片和间距。
- 商品卡支持两行标题、主色价格、标签、销量/库存弱化信息。
- 商品详情将内联样式迁到 `.wxss`，突出价格、认证、运费、阶梯价。
- 底部购买栏增加安全区和主次按钮层级。
- 购物车改成商品卡片化，强化合计与结算按钮。
- 订单列表统一 tab、订单卡、状态 tag 和主行动按钮。
- 个人中心使用同一主色，订单入口图标化，菜单分组。

### 4.3 通用设计系统

- 统一价格格式：`¥` + 加粗数字。
- 统一卡片圆角、阴影、边框和页面背景。
- 统一空状态：标题、说明、主按钮。
- 统一加载/错误态，避免空白页面。
- 修复中文乱码，所有页面验收以正常中文为准。

## 5. 第一期可落地范围

第一期只做低风险视觉和交互改造：

1. `catch-doll-admin/src/App.vue`
2. `catch-doll-admin/src/views/login/index.vue`
3. `catch-doll-admin/src/views/layout/index.vue`
4. `catch-doll-admin/src/views/dashboard/index.vue`
5. `catch-doll-admin/src/views/goods/index.vue`
6. `catch-doll-admin/src/views/order/index.vue`
7. `catch-doll-admin/src/views/public-transfer/index.vue`
8. `catch-doll-admin/src/views/merchant/dashboard.vue`
9. `catch-doll-admin/src/views/merchant/orders.vue`
10. `catch-doll-admin/src/views/merchant/account.vue`
11. `catch-doll-weixin/app.wxss`
12. `catch-doll-weixin/app.json`
13. `catch-doll-weixin/pages/index/index.wxml`
14. `catch-doll-weixin/pages/index/index.wxss`
15. `catch-doll-weixin/pages/goods/detail.wxml`
16. `catch-doll-weixin/pages/goods/detail.wxss`
17. `catch-doll-weixin/pages/cart/cart.wxml`
18. `catch-doll-weixin/pages/cart/cart.wxss`
19. `catch-doll-weixin/pages/order/list.wxml`
20. `catch-doll-weixin/pages/order/list.wxss`
21. `catch-doll-weixin/pages/user/user.wxml`
22. `catch-doll-weixin/pages/user/user.wxss`

不纳入第一期：

- 新增业务接口。
- 修改订单状态流转。
- 新增复杂营销能力。
- 重构权限。
- 重做所有后台页面。

## 6. 文件级验收标准

### `catch-doll-admin/src/App.vue`

- 增加全局 CSS 变量。
- 页面背景统一为 `#f6f7fb`。
- Element Plus 主按钮、卡片、表格、tag 有统一电商视觉。
- 不影响路由渲染。

### `catch-doll-admin/src/views/login/index.vue`

- 首屏清晰显示系统名称和登录卡片。
- 主按钮为橙红实心。
- 移动宽度下表单不溢出。
- 登录逻辑和角色跳转不变。

### `catch-doll-admin/src/views/layout/index.vue`

- 菜单文字、图标、选中态可读。
- 主色统一。
- 内容区间距稳定。
- 所有原菜单权限判断不变。

### `catch-doll-admin/src/views/dashboard/index.vue`

- 第一屏能看到关键指标和待办任务。
- 最新订单状态色与设计系统一致。
- 接口调用不变。

### `catch-doll-admin/src/views/goods/index.vue`

- 筛选区卡片化。
- 商品名称、价格、库存、销量、状态层级清晰。
- 上架、下架、删除、编辑逻辑不变。
- 1366px 宽度下表格不明显拥挤。

### `catch-doll-admin/src/views/order/index.vue`

- 顶部有订单状态快捷筛选。
- 金额、状态、收货信息分层展示。
- 详情抽屉打开逻辑不变。
- 状态颜色统一。

### `catch-doll-admin/src/views/public-transfer/index.vue`

- 顶部显示待确认收款任务提示。
- 凭证、金额、确认、拒绝动作突出。
- 确认/拒绝接口调用不变。

### `catch-doll-admin/src/views/merchant/dashboard.vue`

- 商家核心经营指标第一屏可见。
- 未绑定店铺提示仍清晰。
- 原加载流程不变。

### `catch-doll-admin/src/views/merchant/orders.vue`

- 待发货订单的“发货”动作明显。
- 发货弹窗字段不变。
- 提交发货后仍刷新列表。

### `catch-doll-admin/src/views/merchant/account.vue`

- 余额、冻结、累计收入、累计提现清晰可扫读。
- 提现表单字段和提交逻辑不变。
- 流水表格金额显示更醒目。

### `catch-doll-weixin/app.wxss`

- 新增通用页面背景、卡片、价格、按钮、空状态样式。
- 不影响 `app.json` 页面注册和 tabBar。

### `catch-doll-weixin/app.json`

- `tabBar.selectedColor` 调整为 `#ff5a1f`。
- 导航标题中文正常显示。

### `catch-doll-weixin/pages/index/index.*`

- 商品双列不溢出。
- 搜索、分类、商品点击逻辑不变。
- 图片 fallback 逻辑不变。

### `catch-doll-weixin/pages/goods/detail.*`

- 加购、立即购买、购物车跳转逻辑不变。
- 底部栏不遮挡内容。
- 认证、视频、运费、阶梯价仍按条件展示。

### `catch-doll-weixin/pages/cart/cart.*`

- 更新数量、删除、结算、登录跳转、返回首页逻辑不变。
- 价格和合计清晰。
- 空状态有主行动入口。

### `catch-doll-weixin/pages/order/list.*`

- 状态切换、进入详情、支付、确认收货逻辑不变。
- 不同状态主按钮明确。
- 空订单状态可读。

### `catch-doll-weixin/pages/user/user.*`

- 登录、退出、订单、地址、收藏、优惠券、积分、消息、客服入口逻辑不变。
- 未登录状态清晰。
- 风格与首页和商品详情一致。

## 7. 开发优先级

1. P0：修复中文乱码和全局视觉 token。
2. P1：登录页、后台 layout、后台 dashboard、小程序首页、商品详情、购物车。
3. P2：后台商品、订单、对公转账、商家工作台、商家订单、商家账户。
4. P3：其它后台页面复用同一设计系统逐步替换。

## 8. 验收重点

视觉验收：

- admin 和 weixin 主色一致。
- 后台不再像裸 Element Plus 表格页。
- 小程序商品、价格、购买按钮、订单状态符合常见电商心智。
- 所有中文正常显示。

交互验收：

- 原业务路径不变。
- 页面控件不遮挡、不溢出。
- 移动端底部购买栏和结算栏不遮挡内容。

技术验收：

- 不引入网络资源依赖。
- 不修改接口契约。
- admin 至少运行 `npm run build`。
- 小程序至少运行对应构建或在微信开发者工具预览关键页面。

## 9. 静态预览

静态预览文件：

`docs/ui/ecommerce-style-preview.html`

该预览只表达一期视觉方向，包括后台工作台、商品/订单样式、小程序首页、商品详情购买栏和个人中心风格，不包含业务逻辑。

## 10. 关键参考文件

- `catch-doll-admin/src/views/login/index.vue`
- `catch-doll-admin/src/views/layout/index.vue`
- `catch-doll-admin/src/views/dashboard/index.vue`
- `catch-doll-admin/src/views/goods/index.vue`
- `catch-doll-admin/src/views/order/index.vue`
- `catch-doll-admin/src/views/public-transfer/index.vue`
- `catch-doll-admin/src/views/merchant/dashboard.vue`
- `catch-doll-admin/src/views/merchant/orders.vue`
- `catch-doll-admin/src/views/merchant/account.vue`
- `catch-doll-admin/src/App.vue`
- `catch-doll-weixin/pages/index/index.wxml`
- `catch-doll-weixin/pages/index/index.wxss`
- `catch-doll-weixin/pages/goods/detail.wxml`
- `catch-doll-weixin/pages/goods/detail.wxss`
- `catch-doll-weixin/pages/cart/cart.wxml`
- `catch-doll-weixin/pages/cart/cart.wxss`
- `catch-doll-weixin/pages/order/list.wxml`
- `catch-doll-weixin/pages/order/list.wxss`
- `catch-doll-weixin/pages/user/user.wxml`
- `catch-doll-weixin/pages/user/user.wxss`
