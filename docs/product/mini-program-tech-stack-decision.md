# 小程序技术栈决策记录

日期：2026-05-20  
状态：已决策

## 决策

`catch-doll-mini/` 作为当前正式小程序交付线。

`catch-doll-weixin/` 保留为历史原生微信小程序参考目录，不再承载新增交付需求、构建验收和 CI 门禁。

## 背景

仓库中同时存在两套小程序相关目录：

- `catch-doll-mini/`：UniApp 工程，已具备 `src/manifest.json`、`src/pages.json`、`src/App.vue`、页面源码和 `utils/api.js`，`npm run build:mp-weixin` 可生成微信小程序产物。
- `catch-doll-weixin/`：历史原生微信小程序工程，包含 `app.json`、页面、样式和 `utils/api.js`，可作为迁移参考。

双工程长期并行会导致接口配置、页面文案、功能修复和测试验收重复维护，容易出现只修其中一套目录的问题。

## 执行要求

- 新增小程序需求统一落在 `catch-doll-mini/`。
- CI 保留 `catch-doll-mini npm run build:mp-weixin` 作为正式小程序构建门禁。
- `catch-doll-weixin/` 不再作为发布目标，只用于历史逻辑对照。
- 测试用例、验收报告和 README 统一以 UniApp 小程序为准。

## 验收影响

`TC-P0-001` 按 `catch-doll-mini npm run build:mp-weixin` 通过验收。

技术栈唯一性风险已从“待决策”调整为“已落地，后续跟踪是否有新增需求误投到 `catch-doll-weixin/`”。
