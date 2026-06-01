# 第 1 期测试用例：交易闭环稳定版

生成日期：2026-05-19  
角色：测试经理 agent  
依据：`docs/product/iteration-backlog.md` 推荐第 1 期 P0 范围、现有前后端代码、数据库脚本和接口契约。

## 1. 测试范围

### 1.1 范围内

- 正式 `catch-doll-mini` UniApp 小程序最小交易闭环：首页、分类、搜索、商品详情、购物车、登录、地址、订单列表、订单详情、售后申请、对公凭证上传。
- 订单状态机与定时任务：待支付、待发货、待收货、已完成、已取消、退款中、已退款、待确认运费、待确认收款，以及归档策略。
- 在线支付与对公转账：支付单创建、回调验签、金额校验、幂等处理、凭证提交、后台审核、订单日志。
- 售后仲裁与退款状态闭环：用户申请、商家处理、平台仲裁、退款记录、订单状态同步。
- 权限与数据隔离：普通用户、商家、验机员、管理员的菜单、接口、数据归属边界。
- 商家提现审核与资金冻结闭环：商家申请、冻结金额、管理员审核、打款成功/失败、账户流水。

### 1.2 不测范围

- 秒杀、拼团、复杂营销活动、会员日、满减活动。
- 客服工单、物流轨迹第三方实时查询、媒体资源治理中心。
- 完整运营数据看板、审计中心、对象存储迁移。
- 非第 1 期指定的验机认证增强闭环，只做权限边界和不回归冒烟。

## 2. 前置数据和环境要求

- 后端测试环境：MySQL、Redis 可用，执行 `catch-doll-server/src/main/resources/schema.sql`，按需执行 `catch-doll-db/upgrade_v2_phase1.sql`；本地配置从 `application.yml.example` 派生，不提交密钥。
- 账号与角色：
  - 普通用户 U1、普通用户 U2。
  - 商家 M1 绑定店铺 S1，商家 M2 绑定店铺 S2。
  - 管理员 A1。
  - 验机员 I1。
- 商品数据：
  - G1：S1 店铺，上架，固定运费，库存充足，支持普通支付。
  - G2：S1 店铺，上架，`freightType=3` 线下确认运费。
  - G3：S1 店铺，上架，支持对公转账。
  - G4：S2 店铺，上架，用于跨店铺隔离。
- 订单数据：
  - O1：U1 + S1 待支付订单。
  - O2：U1 + S1 待确认运费订单。
  - O3：U1 + S1 待确认收款订单，含对公凭证。
  - O4：U1 + S1 待发货订单。
  - O5：U1 + S1 待收货订单。
  - O6：U1 + S1 退款中订单。
- 资金数据：S1 `merchant_account.balance >= 1000`、`frozen_amount=0`，至少一条可申请提现记录。
- 文件上传：测试图片文件小于限制；若未接入对象存储，使用本地 `/uploads/...` URL。

## 3. 用例统计

按优先级：P0 30 条，P1 5 条，P2 1 条，共 36 条。  
按主自动化建议：手工 14 条，接口测试 7 条，后端单测 6 条，后端集成测试 7 条，前端构建/冒烟 2 条。

## 4. 端到端验收场景

| ID | 关联需求 | 优先级 | 前置条件 | 步骤 | 预期结果 | 自动化建议 |
|---|---|---|---|---|---|---|
| TC-E2E-001 | 正式 UniApp 小程序交易闭环 | P0 | U1 登录，G1 上架，默认地址存在 | 在 `catch-doll-mini` 浏览首页、进入分类、搜索 G1、进入详情、加购、购物车结算、创建订单 | 订单创建成功，商品快照、地址、金额、运费正确；购物车对应项被清理；订单进入待支付 | 手工 |
| TC-E2E-002 | 在线支付闭环 | P0 | O1 待支付，支付 mock 或沙箱可用 | 用户发起微信/支付宝支付；触发成功回调；刷新订单详情和后台订单列表 | `payStatus=2`，`orderStatus=1` 待发货；`payType` 正确；写入一条订单状态日志 | 手工 |
| TC-E2E-003 | 对公转账审核通过闭环 | P0 | U1 创建 G3 对公订单，A1 可登录后台 | 用户上传凭证并提交；A1 在对公转账页确认收款；用户和商家查看订单 | 凭证记录状态通过；订单从待确认收款进入待发货；支付状态已支付；订单日志可查 | 手工 |
| TC-E2E-004 | 对公转账审核拒绝闭环 | P0 | O3 待确认收款 | A1 拒绝对公转账并填写备注；U1 重新进入订单详情 | 订单回到待支付，`payStatus=6` 已拒绝；拒绝备注可见；允许重新提交有效凭证 | 手工 |
| TC-E2E-005 | 发货到确认收货闭环 | P0 | O4 待发货，M1 登录 | M1 填写物流公司和单号发货；U1 查看订单并确认收货 | 订单先变为待收货，再变为已完成；两次状态变化均写入 `order_status_log` | 接口测试 |
| TC-E2E-006 | 售后仲裁闭环 | P0 | O4 或 O5 可申请售后，后台仲裁入口开发完成 | U1 申请退款；M1 拒绝；U1 发起平台介入；A1 仲裁通过或拒绝 | 售后状态、订单状态、退款处理记录一致；用户、商家、管理员三端展示一致 | 手工 |

## 5. 后端接口和服务测试用例

| ID | 关联需求 | 优先级 | 前置条件 | 步骤 | 预期结果 | 自动化建议 |
|---|---|---|---|---|---|---|
| TC-BE-001 | 订单状态码唯一语义 | P0 | 加载 `OrderStatus` 枚举和定时任务 | 校验 `OrderStatus` 中每个 code 唯一；校验归档不复用 `7` 待确认运费 | 不存在重复语义；若归档保留，应使用独立状态或 `archived` 字段 | 后端单测 |
| TC-BE-002 | 定时任务不误改待确认运费 | P0 | 存在状态 `7` 待确认运费订单，更新时间超过 7 天 | 执行 `OrderScheduledTask.autoArchiveOrder()` | 待确认运费订单状态仍为 `7`；不会被当作已归档订单处理 | 后端单测 |
| TC-BE-003 | 自动取消待支付订单 | P0 | O1 创建时间超过 30 分钟，状态待支付 | 执行 `autoCancelOrder()` | O1 变为已取消；写入系统操作状态日志；非待支付订单不受影响 | 后端集成测试 |
| TC-BE-004 | 自动确认收货 | P0 | O5 发货时间超过 7 天，状态待收货 | 执行 `autoConfirmOrder()` | O5 变为已完成；写入系统操作状态日志；未发货订单不受影响 | 后端集成测试 |
| TC-BE-005 | 创建订单金额和库存校验 | P0 | G1 库存充足，另准备库存不足商品 | 调用 `/api/order/create` 创建正常订单和超库存订单 | 正常订单金额、运费、快照正确；超库存返回业务错误且不生成订单 | 后端集成测试 |
| TC-BE-006 | 运费待确认状态流转 | P0 | G2 `freightType=3` | U1 创建订单；M1 调用 `/api/order/freight/confirm` 确认运费 | 初始为待确认运费；确认后变待支付，`freightStatus=2`，`payAmount=total+freight` | 后端单测 |
| TC-BE-007 | 支付回调验签与金额校验 | P0 | O1 待支付，支付服务可替身 | 调用微信/支付宝回调，分别覆盖验签失败、金额不匹配、成功 | 失败场景不改订单；成功场景支付状态已支付并进入待发货 | 后端集成测试 |
| TC-BE-008 | 支付回调幂等 | P0 | O1 已被首次成功回调处理 | 重复发送同一成功回调 | 不重复扣款/重复日志；订单仍为待发货；接口返回可接受结果 | 后端集成测试 |
| TC-BE-009 | 对公凭证金额和必填校验 | P0 | O3 待确认收款或 O1 待支付 | 提交空凭证、错误金额、正确金额凭证 | 空凭证和错误金额失败；正确提交生成或更新 `public_transfer_record`，订单待确认收款 | 后端单测 |
| TC-BE-010 | 对公审核状态日志 | P0 | 存在待审核对公记录 | A1 分别执行通过和拒绝 | 通过写入支付成功状态日志；拒绝回到待支付且拒绝原因保留；需补齐拒绝日志验收 | 后端单测 |
| TC-BE-011 | 商家提现申请冻结资金 | P1 | S1 账户余额 1000，冻结 0 | M1 申请提现 200；查询账户、提现记录、流水 | 冻结金额增加 200；生成待审核提现记录；生成提现流水；可提现金额减少 | 后端集成测试 |
| TC-BE-012 | 退款接口状态校验 | P0 | O4 待发货、O5 待收货、O1 待支付 | 对不同状态订单调用 `/api/refund/apply` | 仅待发货/待收货允许申请；金额不得大于实付；订单进入退款中 | 接口测试 |

## 6. 管理后台操作流测试用例

| ID | 关联需求 | 优先级 | 前置条件 | 步骤 | 预期结果 | 自动化建议 |
|---|---|---|---|---|---|---|
| TC-ADM-001 | 后台角色路由 | P0 | A1、M1、I1 登录信息可切换 | 分别访问 `/dashboard`、`/merchant/dashboard`、`/inspector/tasks`、`/public-transfer` | A1 可访问管理员页面；M1 只能访问商家页面；I1 只能访问验机任务；越权跳转登录或拒绝 | 手工 |
| TC-ADM-002 | 订单管理新状态展示 | P0 | 后台存在状态 7、8、退款中订单 | 在订单管理按状态筛选并查看详情抽屉 | 状态文案、支付方式、支付状态、凭证、运费字段准确展示 | 手工 |
| TC-ADM-003 | 对公转账审核页 | P0 | 存在待审核对公凭证 | 进入 `/public-transfer`，查看凭证并通过/拒绝 | 列表只展示待审核记录；审核后列表刷新；订单状态按通过/拒绝流转 | 手工 |
| TC-ADM-004 | 管理员售后仲裁入口 | P0 | 管理员仲裁页面开发完成，存在商家拒绝售后单 | A1 查看全部售后、筛选状态、查看凭证、仲裁通过/拒绝 | 可处理跨店铺售后；仲裁后售后记录和订单状态同步；商家页面只见本店售后 | 手工 |
| TC-ADM-005 | 商家提现后台审核 | P1 | 存在 M1 待审核提现记录 | A1 在后台审核通过、确认打款、标记打款失败各执行一次 | 通过后扣减余额和冻结金额；失败后释放冻结金额；备注和流水完整 | 接口测试 |
| TC-ADM-006 | 管理后台缺口验收 | P1 | 开发完成后 | 检查菜单是否包含对公转账、售后仲裁、提现审核；检查页面空态、错误态、分页 | 关键流程都有后台兜底入口；无入口则第 1 期不可验收 | 手工 |

## 7. 小程序用户流测试用例

| ID | 关联需求 | 优先级 | 前置条件 | 步骤 | 预期结果 | 自动化建议 |
|---|---|---|---|---|---|---|
| TC-MINI-001 | `catch-doll-mini` 构建可交付 | P0 | `catch-doll-mini` 已迁移或重建页面 | 执行 `npm run build:mp-weixin` | 构建通过；存在 `App.vue`、`pages.json`、交易闭环页面；不依赖 `dist` 源码 | 前端构建/冒烟 |
| TC-MINI-002 | 登录和 token 注入 | P0 | U1 账号可用 | 未登录访问购物车/下单触发登录；登录后重试接口 | 未登录提示并跳转登录；登录后请求携带 Bearer token；401 清理本地登录态 | 手工 |
| TC-MINI-003 | 商品浏览与详情 | P0 | G1、G2、G3 已上架 | 首页、分类、搜索进入商品详情 | 商品图、价格、库存、运费类型、是否支持对公、认证快照字段展示稳定 | 手工 |
| TC-MINI-004 | 购物车与地址下单 | P0 | U1 有默认地址 | 加购、改数量、删除、结算 | 购物车列表只含 U1 数据；默认地址正确带入；跨店铺购物车按规则拆单或明确拦截 | 手工 |
| TC-MINI-005 | 订单详情支付和凭证上传 | P0 | O1、O3 存在 | O1 在线支付；O3 选择图片上传并提交对公凭证 | 在线支付刷新状态；上传返回 URL；对公提交后显示待审核状态 | 手工 |
| TC-MINI-006 | 售后申请入口 | P1 | O4/O5 可售后 | 从订单详情进入售后申请，填写原因、金额、图片并提交 | 合法申请成功；非法金额被拦截；提交后订单详情显示退款中或售后入口状态 | 前端构建/冒烟 |

## 8. 权限、数据隔离、资金一致性、状态机、异常回滚测试

| ID | 关联需求 | 优先级 | 前置条件 | 步骤 | 预期结果 | 自动化建议 |
|---|---|---|---|---|---|---|
| TC-RISK-001 | 用户数据隔离 | P0 | U1、U2 各有订单、地址、收藏、消息 | U2 使用自己的 token 请求 U1 的订单详情、地址更新、售后详情 | 返回 403 或业务无权；不得返回 U1 数据 | 接口测试 |
| TC-RISK-002 | 商家数据隔离 | P0 | S1、S2 各有订单和售后 | M1 请求 S2 的订单、售后、账户、提现记录接口 | 返回 403；后台商家菜单不展示 S2 数据 | 接口测试 |
| TC-RISK-003 | 验机员访问边界 | P0 | I1 有分配任务，另有未分配任务 | I1 查询任务列表、详情、接单、开始、提交报告 | 只能处理分配给 I1 的任务；未分配任务返回 403 | 接口测试 |
| TC-RISK-004 | 资金一致性回滚 | P0 | S1 账户余额 1000，提现事务可模拟异常 | 在提现申请保存记录后模拟账户更新失败；在审核扣款后模拟流水失败 | 事务整体回滚；余额、冻结金额、提现记录、流水无半成品 | 后端集成测试 |
| TC-RISK-005 | 不信任前端 userId | P1 | U1 登录，准备伪造请求体 userId=U2 | 调用评价、售后、收藏、地址等高风险接口 | 服务端使用 token 用户身份；请求体 userId 被忽略或拒绝；不得写入 U2 数据 | 后端单测 |
| TC-RISK-006 | 旧数据和状态兼容 | P2 | 存在 1.0 老订单，无新增字段值 | 查询订单列表、详情、定时任务扫描、后台筛选 | 空字段有默认值或兼容展示；老订单不因新增字段报错；状态文案不显示未知 | 接口测试 |

## 9. 回归检查清单

- 登录鉴权：用户、管理员、商家、验机员登录与 token 过期处理。
- 商品浏览：列表、推荐、分类、详情、图片 URL 回显。
- 购物车：添加、修改数量、删除、清空、跨店铺规则。
- 地址：新增、修改、删除、默认地址。
- 订单：创建、取消、详情、列表筛选、状态日志。
- 支付：微信/支付宝创建、回调验签、金额校验、幂等、mock 开关。
- 对公转账：凭证上传、提交、审核通过、审核拒绝、重新提交。
- 商家履约：订单列表、发货、售后处理、账户流水、提现申请。
- 售后退款：用户申请、撤销、商家同意/拒绝、平台仲裁、退款记录。
- 权限隔离：普通用户、商家、验机员、管理员所有关键接口抽样越权。
- 定时任务：自动取消、自动收货、归档策略，不误改待确认运费。
- 数据库兼容：`schema.sql` 与 `catch-doll-db/*.sql` 在干净库和升级库均可执行。

## 10. 建议执行命令

后端：

```bash
cd catch-doll-server
mvn test
mvn -Dtest=OrderServiceReliabilityTest test
mvn -DskipTests package
```

管理后台：

```bash
cd catch-doll-admin
npm run build
```

小程序：

```bash
cd catch-doll-mini
npm run build:mp-weixin
```

接口联调建议使用固定测试数据执行 Postman/Newman 或等价脚本，覆盖 `/api/order/*`、`/api/pay/*`、`/api/refund/*`、`/api/merchant/*`、`/api/cart/*`、`/api/address/*`。

## 11. 最高风险测试项

- `OrderScheduledTask` 当前仍使用 `STATUS_ARCHIVED = 7`，与 `PENDING_FREIGHT_CONFIRM(7)` 冲突，可能把已完成订单归档成“待确认运费”，也会污染后台状态筛选。
- 对公转账拒绝路径需要验证订单日志和重新提交能力；通过路径涉及 `markOrderPaid` 后再次 `updateById`，需防止字段覆盖和重复日志。
- 管理员售后仲裁页面与商家提现审核后台入口目前从前端文件看不完整，属于开发完成后的阻塞验收项。
- `GoodsCommentController` 仍从请求体读取 `userId`，权限隔离验收必须覆盖“不信任前端 userId”。
- 商家提现申请涉及提现记录、账户冻结、流水三处写入，必须以事务和回滚用例兜底。

## 12. 推荐开发经理优先实现顺序

1. 收敛订单状态机、数据库状态字典和定时任务归档策略，并先补自动化测试。
2. 补齐后端交易核心：订单创建、运费确认、在线支付回调、对公提交/审核、订单日志。
3. 补管理员兜底入口：对公审核完善、售后仲裁、提现审核/打款/失败回退。
4. 补正式 `catch-doll-mini` 最小页面和 API 接入，先保证浏览、加购、下单、支付/对公、售后申请。
5. 做全角色权限与数据隔离验收，修掉信任请求体 userId、shopId 的接口。
6. 做资金一致性和异常回滚测试，再进入全量回归。

## 13. 关键已读文件

- `docs/product/iteration-backlog.md`
- `docs/API-CONTRACT.md`
- `2.0接口改造清单.md`
- `2.0升级开发测试计划.md`
- `catch-doll-admin/src/router/index.js`
- `catch-doll-admin/src/views/order/index.vue`
- `catch-doll-admin/src/views/public-transfer/index.vue`
- `catch-doll-admin/src/views/merchant/refunds.vue`
- `catch-doll-admin/src/views/merchant/account.vue`
- `catch-doll-admin/src/api/order.js`
- `catch-doll-admin/src/api/publicTransfer.js`
- `catch-doll-admin/src/api/refund.js`
- `catch-doll-admin/src/api/merchant.js`
- `catch-doll-mini/package.json`
- `catch-doll-mini/vite.config.ts`
- `catch-doll-weixin/app.json`
- `catch-doll-weixin/utils/api.js`
- `catch-doll-weixin/pages/cart/cart.js`
- `catch-doll-weixin/pages/order/detail.js`
- `catch-doll-weixin/pages/refund/apply.js`
- `catch-doll-server/src/main/java/com/catchdoll/server/controller/OrderController.java`
- `catch-doll-server/src/main/java/com/catchdoll/server/controller/PaymentController.java`
- `catch-doll-server/src/main/java/com/catchdoll/server/controller/RefundController.java`
- `catch-doll-server/src/main/java/com/catchdoll/server/controller/MerchantController.java`
- `catch-doll-server/src/main/java/com/catchdoll/server/controller/GoodsCommentController.java`
- `catch-doll-server/src/main/java/com/catchdoll/server/service/OrderService.java`
- `catch-doll-server/src/main/java/com/catchdoll/server/service/PaymentApplicationService.java`
- `catch-doll-server/src/main/java/com/catchdoll/server/service/AuthService.java`
- `catch-doll-server/src/main/java/com/catchdoll/server/enums/OrderStatus.java`
- `catch-doll-server/src/main/java/com/catchdoll/server/task/OrderScheduledTask.java`
- `catch-doll-server/src/main/java/com/catchdoll/server/security/SecurityPaths.java`
- `catch-doll-server/src/main/resources/schema.sql`
- `catch-doll-server/src/test/java/com/catchdoll/server/service/OrderServiceReliabilityTest.java`
- `catch-doll-db/upgrade_v2_phase1.sql`
- `catch-doll-db/init.sql`
