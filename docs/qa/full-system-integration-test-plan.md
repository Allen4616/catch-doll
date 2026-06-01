# 全系统集成测试用例与覆盖清单

整理日期：2026-05-21  
整理角色：测试经理  
资料来源：

- `catch-doll-server/src/test/java`
- `catch-doll-admin/scripts/verify-*`
- `catch-doll-mini/scripts/verify-*`
- `docs/qa`
- `.github/workflows/ci.yml`

## 1. 覆盖结论

当前仓库已经具备后端 JUnit 自动化、管理端源码契约校验、小程序源码契约校验、数据库迁移清单校验和 CI 门禁。已有测试覆盖了订单状态机、支付参数、对公转账、售后仲裁、商家提现、首页装修、运费确认、权限隔离、文件上传安全、基础安全配置和数据库迁移脚本完整性。

现有自动化以单模块测试和源码契约检查为主，CI 可以并行验证后端、管理端、小程序和数据库脚本，但尚未形成“真实后端 + 真实 MySQL/Redis + 管理端浏览器 + 微信开发者工具小程序”的完整端到端联调自动化。

## 2. 后端已存在测试用例

执行入口：`cd catch-doll-server && mvn test`

| 测试类 | 已覆盖用例 | 类型 |
| --- | --- | --- |
| `FileControllerTest` | 超过 5MB 图片上传拒绝、伪造图片扩展名但 MIME 非图片拒绝、合法图片保存到上传根目录、删除接口拒绝路径穿越 | 单模块测试 |
| `HomeModuleControllerTest` | 有效首页模块按排序返回、管理员新增模块并默认启用、管理员排序、复制模块、复制不存在模块报错 | 后端单模块测试，支撑首页装修跨端契约 |
| `MerchantControllerTest` | 商家提现缺少收款银行信息时拒绝，且不冻结资金、不创建提现记录、不写流水 | 单模块测试 |
| `RefundControllerTest` | 用户申请售后写订单状态日志、商家拒绝已发货售后恢复待收货、平台仲裁同意退款、平台仲裁拒绝并恢复订单状态 | 后端单模块测试，覆盖售后跨角色状态流 |
| `SecurityConfigurationReviewTest` | H2 控制台不开放、登录/注册/商品/公告匿名路径仍开放、CORS credentials 使用显式白名单、默认配置不硬编码 dev profile/JWT secret/SQL stdout 日志 | 配置与安全单模块测试 |
| `AuthServiceAccessControlTest` | 商家只能访问自有店铺、管理员可访问任意店铺、商家可查看本店订单但不能执行买家动作、买家只能操作自己的订单 | 权限单模块测试 |
| `MerchantFundServiceTest` | 提现审核通过扣减余额和冻结金额、打款失败回退可用余额/冻结金额/累计提现并记录流水 | 资金服务单模块测试 |
| `OrderServiceReliabilityTest` | 对公凭证金额校验、商家不能替用户取消/确认收货/提交对公凭证、支付回调幂等置为已支付、待确认运费订单不能直接在线支付、待付款订单不能发货或确认运费、对公提交/拒绝写订单状态日志、自动归档状态保护 | 订单服务单模块测试，覆盖多业务流集成规则 |
| `WechatPayServiceTest` | 微信小程序支付创建结果包含 `appId`、`timeStamp`、`nonceStr`、`package`、`signType`、`paySign` | 支付服务单模块测试 |

后端覆盖属性：

- 单模块测试：文件上传、安全配置、权限服务、资金服务、订单服务、退款控制器、支付服务。
- 跨模块/集成验证：订单状态日志、支付回调、对公转账、售后仲裁、首页装修模块、商家提现资金流虽然以 mock/单元方式执行，但验证了服务之间的状态契约。
- 缺口：未在自动化中启动真实 Spring Boot 应用并通过 HTTP 调用全链路接口；未连接真实 MySQL/Redis 执行事务、锁、缓存和 SQL 兼容性回归。

## 3. 管理端已存在测试用例

执行入口：

- `cd catch-doll-admin && npm run test:freight`
- `cd catch-doll-admin && npm run test:fund`
- `cd catch-doll-admin && npm run test:home-decoration`
- `cd catch-doll-admin && npm run build`

| 脚本 | 已覆盖用例 | 类型 |
| --- | --- | --- |
| `scripts/verify-freight-confirm-contract.js` | `order.js` 暴露 `confirmFreight` 和 `/order/freight/confirm`；商家订单页识别待确认运费状态 `7`；提供运费金额输入；提交确认运费 | 管理端单模块源码契约测试，支撑订单跨端流 |
| `scripts/verify-merchant-fund-contract.js` | 商家账户、资金流水、提现申请接口；管理员提现列表/审核/已打款/打款失败接口；商家账户页银行字段、余额/冻结/累计提现/流水展示；管理员审核页处理待审核、已审核、打款失败状态 | 管理端单模块源码契约测试，支撑资金闭环 |
| `scripts/verify-home-decoration-contract.js` | 首页装修 API；路由和菜单入口；视频、商品宫格、轮播、公告、分类导航；编辑 `contentJson`、排序、状态；组件库搜索；拖拽排序/复制；保存前校验；Phase 3/4 高级模块类型 | 管理端单模块源码契约测试，支撑首页装修跨端发布 |

管理端覆盖属性：

- 单模块测试：脚本通过静态源码字符串校验关键 API、页面入口和交互函数存在。
- 跨模块/集成验证：与后端接口路径、小程序展示能力形成契约闭环，但不发起真实 HTTP 请求，不驱动真实浏览器。
- 缺口：未覆盖 Element Plus UI 真实渲染、登录态、路由守卫、浏览器交互、接口异常态和多角色账号切换。

## 4. 小程序已存在测试用例

执行入口：

- `cd catch-doll-mini && npm run test:transaction`
- `cd catch-doll-mini && npm run test:freight`
- `cd catch-doll-mini && npm run test:home-decoration`
- `cd catch-doll-mini && npm run test:category`
- `cd catch-doll-mini && npm run build:mp-weixin`

| 脚本 | 已覆盖用例 | 类型 |
| --- | --- | --- |
| `scripts/verify-transaction-contract.js` | 在线支付调用 `/pay/wechat/create`；禁止小程序直接调用 `/order/pay`；保留测试环境 `/pay/mock/success`；订单详情调用 `uni.requestPayment`；保留对公凭证提交 `/order/public-transfer/submit` | 小程序单模块源码契约测试，支撑支付集成 |
| `scripts/verify-freight-confirm-contract.js` | 订单详情展示待确认运费提示；待确认运费状态不展示支付面板；商家确认后展示运费金额 | 小程序单模块源码契约测试，支撑运费闭环 |
| `scripts/verify-home-decoration-contract.js` | 首页调用 `/home/module/active`；渲染后端首页模块；支持视频、轮播、公告、商品宫格、分类导航；无后端模块时回退商品列表；支持高级营销模块、搜索模块、商品组和空态文案 | 小程序单模块源码契约测试，支撑首页装修集成 |
| `scripts/verify-category-contract.js` | 分类页顶部导航和搜索、品牌信息和公告、左侧分类菜单、按分类加载商品、商品详情和购物车快捷动作 | 小程序单模块源码契约测试 |

小程序覆盖属性：

- 单模块测试：脚本通过静态源码字符串校验页面能力和 API 契约存在。
- 跨模块/集成验证：支付、对公转账、运费确认、首页装修与后端/管理端存在接口和状态契约。
- 缺口：未启动微信开发者工具执行真实小程序页面，不覆盖 `uni.requestPayment` 真机/模拟器行为、微信登录授权、接口网络失败、页面跳转和用户手势。

## 5. 数据库迁移已存在测试用例

执行入口：`cd catch-doll-db && node validate-migration-manifest.js`

| 文件 | 已覆盖用例 | 类型 |
| --- | --- | --- |
| `migration-manifest.json` | 管理 `init.sql`、`upgrade_goods_fields.sql`、`upgrade_group_buy.sql`、`upgrade_points_goods.sql`、`upgrade_seckill.sql`、`upgrade_v2_phase1.sql`、`upgrade_home_module.sql` 的执行顺序和 SHA-256 | 数据库迁移清单测试 |
| `validate-migration-manifest.js` | 校验脚本列表非空、order 连续、文件名合法、order/file 不重复、SQL 文件存在、hash 匹配、所有 SQL 文件均纳入 manifest | 单模块脚本测试 |

数据库覆盖属性：

- 单模块测试：校验迁移脚本治理和文件完整性。
- 跨模块/集成验证：CI 中作为数据库迁移门禁，防止遗漏 SQL 文件或脚本被无记录修改。
- 缺口：未在真实 MySQL 中按顺序执行初始化和升级；未验证幂等性、旧库升级兼容、实体/Mapper 与表结构匹配、索引和约束有效性。

## 6. CI 已存在测试用例

CI 文件：`.github/workflows/ci.yml`

触发条件：

- `pull_request`
- `push` 到 `main` 或 `master`

| Job | 命令 | 覆盖范围 | 类型 |
| --- | --- | --- | --- |
| `backend` | `mvn test` | 后端 JUnit 自动化 | 单模块自动化 |
| `admin` | `npm ci`; `npm run test:freight`; `npm run test:fund`; `npm run test:home-decoration`; `npm run build` | 管理端契约测试和生产构建 | 单模块自动化，含接口契约 |
| `mini-uniapp` | `npm ci`; `npm run test:transaction`; `npm run test:freight`; `npm run test:home-decoration`; `npm run test:category`; `npm run build:mp-weixin` | 小程序契约测试和微信小程序构建 | 单模块自动化，含接口契约 |
| `db-migrations` | `node validate-migration-manifest.js` | 数据库迁移脚本清单和 hash | 单模块自动化 |

CI 覆盖属性：

- 单模块测试：四个 job 分别验证后端、管理端、小程序和数据库脚本。
- 跨模块/集成验证：通过接口路径和状态契约串联支付、对公转账、运费确认、首页装修、资金和售后能力，但不启动服务互相调用。
- 缺口：CI 未提供 MySQL/Redis service container，未启动后端 API，未跑浏览器 E2E，未跑微信开发者工具或 `uni-automator`。

## 7. 既有 QA 文档覆盖

| 文档 | 覆盖内容 | 状态归类 |
| --- | --- | --- |
| `docs/qa/phase-1-test-cases.md` | 交易闭环稳定版测试范围、数据前置、端到端验收、后端接口和服务、管理后台、小程序、权限/资金/状态机/回滚、回归命令和风险项 | 全系统测试用例设计 |
| `docs/qa/product-p0-iteration-test-cases.md` | UniApp 交易闭环、支付与对公转账、订单状态机、售后仲裁、权限隔离、商家提现、运费确认 | P0 业务集成用例设计 |
| `docs/qa/product-p0-iteration-test-report.md` | 记录 P0 迭代测试结果，后端和前端契约测试通过，部分小程序真实交易闭环仍为部分通过 | 测试执行报告 |
| `docs/qa/home-decoration-test-cases.md` | 首页装修后台模块管理、小程序模块渲染、权限公开访问、组件库、预览联动、属性面板、组件冒烟、发布回退和异常兜底 | 首页装修专项用例 |
| `docs/qa/code-review-optimization-test-cases.md` | 小程序构建链路、安全配置、CORS、后端核心业务、构建体积、数据库版本管理、CI 门禁等优化项测试 | 代码 Review 优化项用例 |
| `docs/qa/code-review-optimization-test-report.md` | 记录后端安全/订单/文件上传、后端打包、管理端构建、小程序构建、数据库脚本治理等通过情况 | 测试执行报告 |

## 8. 全系统集成测试建议执行矩阵

| 阶段 | 模块 | 命令 | 目标 | 通过口径 |
| --- | --- | --- | --- | --- |
| 1 | 后端 | `cd catch-doll-server && mvn test` | 执行全部后端自动化 | 38 条 JUnit 测试方法通过，无失败和错误 |
| 2 | 后端打包 | `cd catch-doll-server && mvn -DskipTests package` | 验证可交付 JAR | `target` 下生成可运行 JAR |
| 3 | 数据库迁移 | `cd catch-doll-db && node validate-migration-manifest.js` | 校验迁移清单、顺序、hash 和遗漏 SQL | 输出 `Validated 7 database scripts.` |
| 4 | 管理端契约 | `cd catch-doll-admin && npm run test:freight && npm run test:fund && npm run test:home-decoration` | 验证管理端运费、资金、首页装修契约 | 三个 verify 脚本均通过 |
| 5 | 管理端构建 | `cd catch-doll-admin && npm run build` | 验证生产构建 | Vite 构建成功 |
| 6 | 小程序契约 | `cd catch-doll-mini && npm run test:transaction && npm run test:freight && npm run test:home-decoration && npm run test:category` | 验证小程序交易、运费、首页装修、分类页契约 | 四个 verify 脚本均通过 |
| 7 | 小程序构建 | `cd catch-doll-mini && npm run build:mp-weixin` | 验证微信小程序产物 | `dist/build/mp-weixin` 生成成功 |
| 8 | CI 对齐 | 在 PR 或 `main/master` push 触发 `.github/workflows/ci.yml` | 验证远端门禁与本地一致 | `backend`、`admin`、`mini-uniapp`、`db-migrations` 全部通过 |
| 9 | 本地真实后端联调 | `cd catch-doll-server && mvn spring-boot:run` | 启动真实 API，供浏览器和小程序连接 | `http://localhost:8080` 可访问，日志无启动错误 |
| 10 | 管理端浏览器联调 | `cd catch-doll-admin && npm run dev` | 使用真实后端验证登录、订单、提现、首页装修、售后仲裁 | 浏览器手工或 E2E 通过关键流 |
| 11 | 小程序开发者工具联调 | `cd catch-doll-mini && npm run dev:mp-weixin`，再用微信开发者工具打开构建产物 | 验证小程序真实页面、登录、支付桥、对公凭证、订单状态 | 模拟器或真机关键流通过 |

建议执行顺序：

1. 先执行阶段 1-8，确保现有自动化和 CI 门禁无回归。
2. 再执行阶段 9-11，用真实运行环境补齐当前自动化缺口。
3. 真实联调阶段必须使用固定测试账号和可回滚测试数据，避免污染生产或共享环境。

## 9. 仍缺失的完整端到端场景

| 缺失场景 | 当前已有覆盖 | 仍需补齐 |
| --- | --- | --- |
| 真实后端 + 管理端浏览器 + 小程序微信开发者工具三端联调 | 后端 JUnit、管理端契约、小程序契约分别覆盖 | 启动真实 API、真实浏览器和微信开发者工具，串联用户下单、支付/对公、商家发货、用户收货、售后、提现 |
| 真实 MySQL/Redis 环境 | 数据库 manifest 校验、后端 mock/单元测试 | 使用 MySQL 初始化和升级脚本建库，连接 Redis，验证事务、锁、缓存、分页 SQL、字符集和索引 |
| 支付真实沙箱或微信支付联调 | `WechatPayServiceTest` 和小程序支付参数契约 | 微信支付沙箱/联调环境验签、回调、重复通知、金额不匹配、网络超时和证书配置 |
| 管理端真实 UI 自动化 | 管理端源码契约和构建 | Playwright/Cypress 覆盖登录、菜单路由、订单审核、提现审核、首页装修拖拽、异常提示 |
| 小程序真实 UI 自动化 | 小程序源码契约和 `build:mp-weixin` | 微信开发者工具 CLI 或 `uni-automator` 覆盖页面跳转、登录授权、支付桥、上传凭证、状态刷新 |
| 数据库升级兼容 | SQL 文件 hash 和顺序校验 | 从旧版本库升级到最新库，验证历史订单、商品、资金、首页模块数据可读写 |
| 多角色并发和权限穿透 | `AuthServiceAccessControlTest` 覆盖核心权限规则 | 真实 token 下的管理员、商家、买家、验机员并发访问，验证跨店铺、跨用户数据隔离 |
| 文件上传真实链路 | `FileControllerTest` 覆盖大小、MIME 和路径穿越 | 浏览器/小程序上传图片和凭证，验证静态资源访问、清理策略、对象存储或本地存储路径 |
| CI 服务化集成 | CI 仅跑单模块 job | 在 CI 增加 MySQL/Redis service container、后端启动健康检查、浏览器 E2E 和小程序自动化入口 |

## 10. 本轮测试经理建议

- 将现有 CI 作为基础质量门禁，保持 `mvn test`、管理端 verify 脚本、小程序 verify 脚本、数据库 manifest 校验和构建命令全部必跑。
- 下一轮优先补真实后端 HTTP 集成测试，覆盖 `/api/order/*`、`/api/pay/*`、`/api/refund/*`、`/api/merchant/*`、`/api/home/module/*`。
- 管理端建议补浏览器 E2E，先覆盖对公审核、提现审核、首页装修发布、售后仲裁四条高风险流。
- 小程序建议接入微信开发者工具自动化或 `uni-automator`，先覆盖首页、分类、订单详情、支付、对公凭证、待确认运费。
- 数据库建议新增“干净库初始化”和“旧库升级”两套执行记录，避免只校验文件 hash 而未验证 SQL 可执行性。
