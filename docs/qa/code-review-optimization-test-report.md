# 代码 Review 优化项测试执行报告

执行日期：2026-05-20  
执行角色：测试经理  
依据用例：`docs/qa/code-review-optimization-test-cases.md`

## 1. 本轮已执行项

| 项目 | 命令/检查 | 结果 | 说明 |
|---|---|---|---|
| 后端安全配置回归 | `mvn -q test` | 通过 | 覆盖 H2 公开路径移除、CORS 白名单、JWT 外部化、SQL stdout 日志迁移 |
| 订单可靠性回归 | `mvn -q test` | 通过 | 自动归档仅处理已完成订单，跳过待确认运费等非法归档状态 |
| 文件上传安全回归 | `mvn -q test` | 通过 | 覆盖超大文件、伪造 MIME、合法图片保存、路径穿越删除 |
| 后端打包 | `mvn -q -DskipTests package` | 通过 | 后端 JAR 可正常生成 |
| 管理端构建 | `npm run build` | 通过 | 最大 JS chunk 已降至 500 kB 以下，Vite 不再提示 chunk 超限 |
| UniApp 小程序构建 | `npm run build:mp-weixin` | 通过 | `catch-doll-mini` 可生成微信小程序发布产物 |
| 数据库脚本治理校验 | `node validate-migration-manifest.js` | 通过 | 6 个 SQL 脚本的顺序、存在性和 SHA-256 哈希均已校验 |
| 乱码/本机地址静态检查 | `rg` 重点模式扫描 | 通过 | 未发现未解释的乱码模式、内置局域网地址或硬编码本机 API 地址 |

## 2. 已修复并验证通过

| 优先级 | 问题 | 处理结果 |
|---|---|---|
| P0 | H2 控制台被纳入公开路径 | 已从统一公开路径移除 |
| P0 | CORS 使用 `*` 且允许 credentials | 已改为显式 allowed origin patterns 配置 |
| P0 | `application.yml` 默认激活 dev | 已改为读取 `SPRING_PROFILES_ACTIVE` |
| P0 | JWT 密钥硬编码在通用配置 | 已改为读取 `JWT_SECRET`，dev 密钥仅放在 dev 配置 |
| P0 | MyBatis SQL stdout 日志在通用配置启用 | 已迁移到 dev 配置 |
| P0 | 小程序构建失败 | `catch-doll-mini npm run build:mp-weixin` 已通过 |
| P0 | 管理端和小程序关键用户可见乱码 | 路由标题、侧边栏、请求提示、小程序导航、README 和交付说明已恢复 UTF-8 中文 |
| P1 | 公开路径重复维护 | `JwtAuthInterceptor` 已复用 `SecurityPaths` |
| P1 | 提现测试前置状态错误 | 已将审核测试的提现状态修正为待审核 `0` |
| P1 | 小程序接口地址硬编码 | `catch-doll-mini` 和 `catch-doll-weixin` 已取消内置本机接口地址，改为配置或本地存储 |
| P1 | 管理端 chunk 过大 | 已改为 Element Plus 组件路径导入并细分 manualChunks，最大 JS chunk 降至 500 kB 以下 |
| P1 | 小程序双工程并存 | 已明确 `catch-doll-mini` 为正式交付线，`catch-doll-weixin` 为历史参考目录，并移除 CI 中原生小程序门禁 |
| P1 | 订单自动归档误处理待确认运费订单 | 已增加循环内状态防御，回归测试通过 |
| P2 | 文件上传安全 | 已增加图片/视频大小限制、MIME 类型校验、路径穿越保护和回归测试 |
| P2 | CI 缺少 UniApp 构建 | 已在 `.github/workflows/ci.yml` 增加 `mini-uniapp` 构建任务 |
| P2 | 数据库迁移治理缺失 | 已增加 `migration-manifest.json`、哈希校验脚本、数据库治理 README 和 CI 校验任务 |

## 3. 仍需跟踪

| 优先级 | 问题 | 当前状态 | 下一步建议 |
|---|---|---|---|
| P2 | 数据库迁移工具化 | 已完成脚本清单治理，尚未接入 Flyway/Liquibase | 生产部署流程稳定后，将现有清单迁移到 Flyway 或 Liquibase |
| P2 | 全量页面逐字校对 | 已修复重点代码路径和文档乱码，未进行人工逐页文案验收 | 进入联调验收时由产品、测试、开发联合走查全页面文案 |

## 4. 测试经理结论

本轮 P0/P1 阻塞项已解除。后端测试和打包通过，管理端构建通过且无 chunk 超限警告，UniApp 小程序构建通过，数据库脚本治理校验通过。

当前可以进入联调环境；后续产品迭代前建议先完成全页面文案走查和数据库迁移工具选型。
