# 抓娃娃设备交易平台迭代 Backlog

生成日期：2026-05-19  
角色视角：产品经理 agent  
范围：`catch-doll-admin`、`catch-doll-mini`、`catch-doll-weixin`、`catch-doll-server`、`catch-doll-db`

## 1. 当前产品现状

本项目已经具备垂直设备交易平台的基础形态：管理员后台、商家工作台页面、验机员任务页、后端交易接口、数据库初始化与升级脚本均已存在。业务覆盖商品、分类、店铺、用户、订单、支付、对公转账、运费、售后、验机认证、优惠券、积分、秒杀、拼团、消息、资金结算等模块。

需要特别注意的是：用户指定的 `catch-doll-mini` 当前只有 UniApp/Vite/TypeScript 配置和依赖文件，没有实际页面；而 `catch-doll-weixin` 存在完整原生微信小程序页面与 API 封装。后续若以 `catch-doll-mini` 作为正式小程序工程，需要迁移或重建用户端页面。

## 2. 优先级统计

| 优先级 | 数量 | 定位 |
|---|---:|---|
| P0 | 6 | 交易闭环、状态可靠性、正式用户端可用性、权限与资金风险 |
| P1 | 9 | 信任体系、复购与营销、商家经营效率、平台运营能力 |
| P2 | 6 | 长期治理、体验增强、运维与审计能力 |

## 3. 推荐第 1 期范围

第 1 期建议只做高价值且范围可控的闭环修复，不扩展复杂营销：

1. 补齐正式 `catch-doll-mini` 用户端最小交易闭环：首页、分类、商品详情、购物车、订单列表/详情、登录、地址、对公凭证上传。
2. 收敛订单状态机与定时任务，修复状态码 `7` 被“待确认运费”和“归档”重复使用的风险。
3. 打通支付与对公转账的可验收闭环：在线支付创建/回调、对公凭证提交、后台审核、订单状态日志。
4. 补齐售后仲裁后台入口和退款状态闭环，避免售后只停留在接口层。
5. 做一次权限与数据隔离验收：普通用户、商家、验机员、管理员访问边界必须可测。

第 1 期验收目标：普通用户可以从浏览商品到下单、支付或提交对公凭证、查看订单状态；商家可以发货和处理售后；管理员可以审核对公转账与仲裁售后；订单状态不会被定时任务误改。

## 4. 第 1 期 Backlog（P0）

| 模块 | 功能名称 | 用户价值 | 现状依据 | 优先级 | 验收标准 |
|---|---|---|---|---|---|
| mini | 正式 UniApp 小程序交易闭环 | 让用户指定的 `catch-doll-mini` 成为可交付小程序，而不是只有构建壳；减少后续双小程序维护成本。 | `catch-doll-mini/package.json` 只有构建脚本；`catch-doll-mini` 未发现 `pages`、`App.vue`、`pages.json`；原生实现存在于 `catch-doll-weixin/app.json`、`catch-doll-weixin/pages/**`、`catch-doll-weixin/utils/api.js`。 | P0 | `catch-doll-mini` 至少具备首页、分类、搜索、商品详情、购物车、登录、地址、订单列表、订单详情、售后申请页面；能调用后端 `/api/goods`、`/api/cart`、`/api/order`、`/api/address`；`npm run build:mp-weixin` 可通过。 |
| server/db | 订单状态机与定时任务收敛 | 防止待确认运费订单被自动归档，保障交易状态可信。 | `catch-doll-server/src/main/java/com/catchdoll/server/enums/OrderStatus.java` 定义 `PENDING_FREIGHT_CONFIRM(7)`；`catch-doll-server/src/main/java/com/catchdoll/server/task/OrderScheduledTask.java` 使用 `STATUS_ARCHIVED = 7`；`catch-doll-server/src/main/resources/schema.sql` 订单状态注释包含 7/8。 | P0 | 状态码只有唯一语义；若需要“已归档”应新增独立状态或归档字段；定时任务不处理待确认运费订单；增加覆盖自动取消、自动收货、归档/归档字段的测试。 |
| 跨端 | 支付与对公转账闭环 | 降低大额设备交易的收款风险，让普通支付和企业对公支付都能被运营核验。 | 后端：`PaymentController.java`、`PaymentApplicationService.java`、`OrderService.java`；后台：`catch-doll-admin/src/views/public-transfer/index.vue`、`catch-doll-admin/src/api/publicTransfer.js`；小程序原生：`catch-doll-weixin/pages/order/detail.js`、`catch-doll-weixin/utils/api.js`。 | P0 | 微信/支付宝创建支付单、回调验签、金额校验、幂等处理可测；对公凭证上传后进入待审核，管理员通过后订单进入待发货，拒绝后回到待支付；订单日志记录每次状态变化。 |
| admin/server | 售后仲裁与退款状态闭环 | 减少售后争议的人工线下处理，让平台具备最终仲裁能力。 | 后端已有 `/api/refund/admin/arbitrate`：`catch-doll-server/src/main/java/com/catchdoll/server/controller/RefundController.java`；后台只有商家售后处理 API：`catch-doll-admin/src/api/refund.js`、页面 `catch-doll-admin/src/views/merchant/refunds.vue`，未见管理员仲裁入口。 | P0 | 管理员后台可查看全部售后单、筛选状态、查看凭证、仲裁通过/拒绝；仲裁结果同步订单状态；售后处理记录可查询；商家拒绝后用户有明确的平台介入路径。 |
| server/admin/mini | 权限与数据隔离验收 | 防止商家越权查看其他店铺订单，防止用户伪造评价/售后等高风险数据。 | 路由按角色限制：`catch-doll-admin/src/router/index.js`；后端认证上下文与路径：`AuthService.java`、`SecurityPaths.java`；部分接口仍接收前端传入 userId，如 `GoodsCommentController.java`。 | P0 | 普通用户只能访问自己的订单、地址、消息、优惠券、收藏；商家只能访问本店商品、订单、售后、资金；验机员只能处理分配任务；评价、售后、收藏等接口用户身份均来自 token，不允许信任请求体 userId。 |
| admin/server | 商家提现审核与资金冻结闭环 | 让商家可提现，也让平台能审核、打款、失败回退，避免资金冻结后无出口。 | 商家提现申请存在于 `catch-doll-server/src/main/java/com/catchdoll/server/controller/MerchantController.java` 和 `catch-doll-admin/src/views/merchant/account.vue`；数据库有 `merchant_account`、`withdraw_record`、`account_flow`、`settle_record`：`catch-doll-server/src/main/resources/schema.sql`。 | P0 | 管理员后台具备提现审核、打款确认、打款失败、备注入口；通过后扣减冻结金额和余额，失败后释放冻结金额；资金流水记录完整；商家端可看到提现状态。 |

## 5. 第 2 期 Backlog（P1）

| 模块 | 功能名称 | 用户价值 | 现状依据 | 优先级 | 验收标准 |
|---|---|---|---|---|---|
| 跨端 | 验机认证与商品信任体系增强 | 二手设备/高客单设备需要平台验机背书，提升成交转化。 | 后端与后台已有基础：`CertificationController.java`、`InspectionController.java`、`catch-doll-admin/src/views/certification/index.vue`、`catch-doll-admin/src/views/inspector/tasks.vue`；商品字段见 `Goods.java`、`schema.sql`。 | P1 | 商家能发起认证申请；管理员可分配验机员并审核报告；验机员可提交报告；商品详情展示认证标签、验机视频、报告摘要；认证状态与商品展示同步。 |
| mini/server | 商品收藏功能落地 | 用户可保存高价设备，提升复访和转化。 | 后端已有 `GoodsCollectController.java`、`goods_collect` 表；原生小程序个人中心目前提示“收藏功能下一批实现”：`catch-doll-weixin/pages/user/user.js`。 | P1 | 商品详情可收藏/取消收藏；个人中心“我的收藏”展示商品列表；下架商品有明确状态；接口按 token 获取用户，不暴露他人收藏。 |
| mini/server/admin | 商品评价与评价治理 | 给买家真实反馈，帮助平台和商家改善履约质量。 | 后端已有 `GoodsCommentController.java`、`GoodsComment.java`；未见小程序评价入口和后台审核/屏蔽页面。 | P1 | 已完成订单可评价一次；商品详情展示评价列表；评价支持图片；后台可隐藏违规评价；评价提交不允许前端伪造 userId/orderId。 |
| mini/server/admin | 客服消息/工单 | 高客单 B2B 设备交易需要售前咨询与售后沟通沉淀。 | 数据库有 `customer_message`：`schema.sql`；原生小程序“联系客服”提示下一批实现：`catch-doll-weixin/pages/user/user.js`；现有用户消息为 `MessageController.java`。 | P1 | 用户可发起咨询；商家/平台可回复；消息支持已读状态；订单/商品可作为会话上下文；后台可检索客服记录。 |
| admin/mini/server | 积分商城闭环 | 提升复购与用户活跃，同时让积分消耗有明确出口。 | 后端已有 `PointsController.java`、`UserPointsServiceImpl.java`、`points_goods` 表；后台没有积分商品管理页面；原生小程序只有 `pages/points/index.js` 展示能力。 | P1 | 管理员可维护积分商品；用户可兑换并生成兑换记录或订单；扣减积分、扣库存、记录流水在同一事务内完成；兑换结果可查询。 |
| admin/mini/server | 优惠券使用闭环与订单联动 | 让优惠券真正影响下单金额，而不仅是领取和展示。 | 后端有 `CouponController.java`、`UserCouponController.java`；小程序 API 有 `getAvailableCoupons`，但 `OrderService.createOrder` 当前折扣金额固定为 0。 | P1 | 下单时可选择可用优惠券；订单保存优惠券快照和折扣金额；优惠券使用后状态变为已使用；取消未支付订单时可按规则退回优惠券。 |
| admin/mini/server | 秒杀/拼团端到端接入 | 利用营销活动拉动设备和配件销量。 | 后端已有 `SeckillController.java`、`GroupBuyController.java`；数据库有 `seckill_activity`、`group_buy_activity`；后台和小程序未见对应页面入口。 | P1 | 管理员可创建、暂停、结束活动；小程序展示活动商品；下单使用活动价格和库存；限购与超卖控制可测。 |
| server/admin | 企业用户资料与会员等级 | 支撑企业采购、对公转账、会员权益和后续发票能力。 | `User.java`、`schema.sql`、`catch-doll-db/upgrade_v2_phase1.sql` 已有企业资料、认证状态、会员等级、成长值字段；接口清单文档提到用户/会员新增接口：`2.0接口改造清单.md`。 | P1 | 用户可提交企业资料；管理员可审核；用户详情展示企业认证状态和会员等级；订单保存买家企业类型快照；会员成长值有明确来源规则。 |
| admin/server | 运营数据统计增强 | 让平台运营能看成交、转化、售后、商家表现，而不只看基础数量。 | 当前后台有 `catch-doll-admin/src/views/statistics/index.vue` 和 `AdminStatController.java`，商家 dashboard 中部分指标仍为 `BigDecimal.ZERO`/0：`MerchantController.java`。 | P1 | 管理后台按日期查看 GMV、订单数、支付转化、退款率、商家排行、商品排行；商家工作台今日成交和账户余额真实计算；统计口径写入文档。 |

## 6. 第 3 期 Backlog（P2）

| 模块 | 功能名称 | 用户价值 | 现状依据 | 优先级 | 验收标准 |
|---|---|---|---|---|---|
| server/db/admin | 操作日志与审计中心 | 关键审核、退款、资金、上下架操作可追责。 | `catch-doll-db/upgrade_v2_phase1.sql` 有 `operation_log` 表；当前未见对应实体、服务、控制器和后台页面。 | P2 | 审核、支付确认、退款仲裁、提现审核、商品上下架写入操作日志；管理员可按操作人、模块、时间检索；日志不可由普通业务接口删除。 |
| server/admin | 文件上传治理与媒体资源管理 | 管理商品图、验机视频、凭证图，降低无效/违规文件风险。 | `FileController.java` 提供图片/视频上传；商品、认证、对公转账均依赖 URL 字段：`Goods.java`、`PublicTransferRecord.java`、`InspectionReport.java`。 | P2 | 上传文件有大小、类型、目录、访问 URL 规则；后台可查看业务关联资源；删除资源需校验引用；支持后续迁移对象存储。 |
| 跨端 | 物流轨迹与异常签收 | 高价设备履约需要透明物流，减少售后争议。 | `ExpressController.java` 已有查询入口；订单发货字段在 `Order.java`、发货接口在 `OrderService.shipOrder`；小程序订单详情只做基础展示。 | P2 | 用户和商家可查看物流轨迹；物流异常有提示；确认收货前展示物流状态；后台可按物流单号检索订单。 |
| mini/admin/server | 搜索筛选与导购增强 | 设备交易依赖品牌、型号、区域、成色、认证等筛选条件，提高找货效率。 | 商品扩展字段已在 `Goods.java` 和 `catch-doll-db/upgrade_goods_fields.sql`；原生小程序搜索只按 keyword 调用 `getGoodsList`：`catch-doll-weixin/pages/search/search.js`。 | P2 | 商品列表支持品牌、型号、价格、地区、成色、认证、是否支持对公/自提筛选；后台商品管理同样支持组合筛选；筛选项与数据库索引匹配。 |
| server/docs | API 契约与错误码治理 | 让开发、测试、后续 agent 能稳定协作，减少接口猜测。 | 已有 `docs/API-CONTRACT.md`、`2.0接口改造清单.md`；当前代码和文档存在接口已实现但计划仍标新增的差异。 | P2 | 每个接口有请求、响应、错误码、权限要求；前后端实际调用与文档一致；新增接口必须同步更新契约文档。 |
| mock/跨端 | Mock 服务与真实接口同步 | 提升前端并行开发效率，避免 mock 与真实后端偏离。 | `catch-doll-server-mock/server.js` 存在轻量 mock；真实后端接口集中在 `catch-doll-server/src/main/java/com/catchdoll/server/controller`。 | P2 | Mock 覆盖第 1/2 期核心接口；响应结构与 `Result` 包装一致；mock 数据覆盖成功、空列表、权限失败、状态流转失败场景。 |

## 7. 迭代拆分建议

### 第 1 期：交易闭环稳定版

范围：P0 全部条目。  
目标：让一个真实用户交易可以完整走通，并修复状态/权限/资金风险。  
不纳入：秒杀、拼团、客服、会员等级、复杂数据看板。

### 第 2 期：信任与复购增强版

范围：验机认证、收藏、评价、优惠券、积分商城、企业用户、运营统计。  
目标：提升高客单设备交易信任感和复购能力。  
依赖：第 1 期订单、支付、权限边界稳定。

### 第 3 期：营销与治理版

范围：秒杀/拼团完整接入、客服工单、操作日志、文件治理、物流轨迹、搜索筛选、API 契约和 mock 同步。  
目标：补齐平台长期运营、审计和协作能力。

## 8. 关键已读文件路径

- `catch-doll-admin/src/router/index.js`
- `catch-doll-admin/src/views/layout/index.vue`
- `catch-doll-admin/src/views/dashboard/index.vue`
- `catch-doll-admin/src/views/goods/index.vue`
- `catch-doll-admin/src/views/order/index.vue`
- `catch-doll-admin/src/views/public-transfer/index.vue`
- `catch-doll-admin/src/views/certification/index.vue`
- `catch-doll-admin/src/views/inspector/tasks.vue`
- `catch-doll-admin/src/views/merchant/dashboard.vue`
- `catch-doll-admin/src/views/merchant/account.vue`
- `catch-doll-admin/src/api/order.js`
- `catch-doll-admin/src/api/merchant.js`
- `catch-doll-admin/src/api/inspection.js`
- `catch-doll-admin/src/api/publicTransfer.js`
- `catch-doll-mini/package.json`
- `catch-doll-mini/vite.config.ts`
- `catch-doll-weixin/app.json`
- `catch-doll-weixin/utils/api.js`
- `catch-doll-weixin/pages/user/user.js`
- `catch-doll-weixin/pages/order/detail.js`
- `catch-doll-weixin/pages/cart/cart.js`
- `catch-doll-weixin/pages/goods/detail.js`
- `catch-doll-server/src/main/java/com/catchdoll/server/controller/OrderController.java`
- `catch-doll-server/src/main/java/com/catchdoll/server/controller/PaymentController.java`
- `catch-doll-server/src/main/java/com/catchdoll/server/controller/RefundController.java`
- `catch-doll-server/src/main/java/com/catchdoll/server/controller/MerchantController.java`
- `catch-doll-server/src/main/java/com/catchdoll/server/controller/InspectionController.java`
- `catch-doll-server/src/main/java/com/catchdoll/server/controller/CertificationController.java`
- `catch-doll-server/src/main/java/com/catchdoll/server/controller/PointsController.java`
- `catch-doll-server/src/main/java/com/catchdoll/server/controller/GoodsCollectController.java`
- `catch-doll-server/src/main/java/com/catchdoll/server/controller/GoodsCommentController.java`
- `catch-doll-server/src/main/java/com/catchdoll/server/controller/SeckillController.java`
- `catch-doll-server/src/main/java/com/catchdoll/server/controller/GroupBuyController.java`
- `catch-doll-server/src/main/java/com/catchdoll/server/service/OrderService.java`
- `catch-doll-server/src/main/java/com/catchdoll/server/service/PaymentApplicationService.java`
- `catch-doll-server/src/main/java/com/catchdoll/server/service/UserPointsServiceImpl.java`
- `catch-doll-server/src/main/java/com/catchdoll/server/task/OrderScheduledTask.java`
- `catch-doll-server/src/main/java/com/catchdoll/server/enums/OrderStatus.java`
- `catch-doll-server/src/main/java/com/catchdoll/server/security/SecurityPaths.java`
- `catch-doll-server/src/main/resources/schema.sql`
- `catch-doll-server/src/main/resources/data.sql`
- `catch-doll-server/src/test/java/com/catchdoll/server/service/OrderServiceReliabilityTest.java`
- `catch-doll-db/init.sql`
- `catch-doll-db/upgrade_v2_phase1.sql`
- `catch-doll-db/upgrade_goods_fields.sql`
- `catch-doll-db/upgrade_seckill.sql`
- `catch-doll-db/upgrade_group_buy.sql`
- `catch-doll-db/upgrade_points_goods.sql`
- `2.0接口改造清单.md`
- `2.0升级开发测试计划.md`
- `docs/API-CONTRACT.md`
