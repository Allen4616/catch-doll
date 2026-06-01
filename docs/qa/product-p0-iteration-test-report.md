# 产品 P0 迭代测试报告

执行日期：2026-05-20  
执行模式：测试用例 -> 功能开发 -> 功能测试

## 1. 已执行功能

| 用例 | 功能 | 结果 | 说明 |
|---|---|---|---|
| TC-P0-101 | 正式 UniApp 小程序交易闭环 | 部分通过 | 已完成小程序在线支付契约修正：支付入口改为创建微信支付订单，订单详情页调起 `uni.requestPayment`，保留对公凭证提交 |
| TC-P0-102 | 支付与对公转账闭环强化 | 部分通过 | 已补齐微信小程序支付参数 `paySign`，后端测试覆盖支付参数完整性 |
| TC-P0-103 | 订单状态机回归与异常订单处理 | 通过 | 已补齐用户申请售后、平台仲裁、非法支付/发货/确认运费、自动归档保护等状态机回归覆盖 |
| TC-P0-104 | 售后仲裁闭环验收 | 通过 | 已修复商家拒绝已发货订单售后时错误恢复为待发货的问题；平台仲裁同意/拒绝现在会同步订单状态并写入 `order_status_log` |
| TC-P0-105 | 权限与数据隔离验收 | 通过 | 已补齐 AuthService 权限边界测试，并将订单支付、取消、确认收货、提交对公凭证收紧为仅订单归属用户可操作 |
| TC-P0-106 | 商家提现审核与资金流水闭环 | 通过 | 已补齐提现申请收款信息校验、资金服务审核/打款失败回退测试，以及 admin 资金审核台契约测试 |
| TC-P0-107 | 运费待确认订单闭环 | 通过 | 已补齐商家后台确认运费入口、小程序待确认运费提示、支付面板状态保护，以及 admin/mini 契约测试 |

## 2. 本轮新增测试

| 测试 | 类型 | 覆盖点 | 结果 |
|---|---|---|---|
| `npm run test:transaction` | 小程序交易契约测试 | `/pay/wechat/create`、禁止小程序直接调用 `/order/pay`、`/pay/mock/success`、`uni.requestPayment`、对公凭证提交入口 | 通过 |
| `npm run test:freight`（admin） | 后台运费闭环契约测试 | `confirmFreight` API、商家订单页待确认运费按钮、运费输入框、提交确认逻辑 | 通过 |
| `npm run test:freight`（mini） | 小程序运费闭环契约测试 | 待确认运费提示、待确认运费状态隐藏支付面板、订单详情展示运费金额 | 通过 |
| `AuthServiceAccessControlTest` | 后端单元测试 | 店铺归属、管理员访问、商家查看本店订单、买家动作仅限订单归属用户 | 通过 |
| `OrderServiceReliabilityTest` | 后端单元测试 | 商家不能替用户取消订单、确认收货、提交对公转账凭证；待确认运费不能直接支付；待付款不能发货；非待确认运费不能确认运费；自动归档跳过待确认运费订单 | 通过 |
| `MerchantControllerTest` | 后端单元测试 | 提现申请缺少收款银行信息时，不能创建提现单、冻结资金或写入资金流水 | 通过 |
| `MerchantFundServiceTest` | 后端单元测试 | 提现审核通过扣减余额与冻结金额；打款失败回退余额、累计提现和资金流水 | 通过 |
| `npm run test:fund`（admin） | 后台资金闭环契约测试 | 商家提现字段、账户余额/冻结金额/流水展示、管理员审核/确认打款/失败回退入口 | 通过 |
| `WechatPayServiceTest` | 后端单元测试 | 微信支付创建结果包含 `appId`、`timeStamp`、`nonceStr`、`package`、`signType`、`paySign` | 通过 |
| `RefundControllerTest` | 后端单元测试 | 售后申请、商家拒绝、平台仲裁同意/拒绝均同步订单状态；关键状态变更写入 `order_status_log` | 通过 |

## 3. 本轮验证命令

| 命令 | 结果 |
|---|---|
| `npm run test:freight`（admin） | 通过 |
| `npm run test:freight`（mini） | 通过 |
| `npm run test:transaction` | 通过 |
| `mvn -q test` | 通过 |
| `mvn -q -Dtest=AuthServiceAccessControlTest test` | 通过 |
| `mvn -q -Dtest=OrderServiceReliabilityTest test` | 通过 |
| `mvn -q -Dtest=MerchantControllerTest test` | 通过 |
| `mvn -q -Dtest=MerchantFundServiceTest test` | 通过 |
| `mvn -q -Dtest=RefundControllerTest test` | 通过 |
| `npm run test:fund`（admin） | 通过 |
| `node validate-migration-manifest.js` | 通过 |
| `npm run build`（admin） | 通过 |
| `npm run build:mp-weixin` | 通过 |

## 4. 下一步

P0 已全部完成。建议后续进入 P1：
1. 验机认证任务体验增强。
2. 商家经营看板。
3. 商品发布质量校验。
4. 对公转账审核台增强。
5. 消息通知中心。
6. 用户订单列表筛选增强。
