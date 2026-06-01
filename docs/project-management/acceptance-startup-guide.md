# 验收启动指南

日期：2026-05-28

## 一键启动

在项目根目录执行：

```bat
scripts\start-acceptance.bat
```

脚本会打开 3 个独立窗口，父脚本退出后服务仍会继续运行。

| 窗口 | 服务 | 地址或产物 |
| --- | --- | --- |
| `catch-doll-server` | 后端 API | `http://127.0.0.1:8080` |
| `catch-doll-admin` | 管理后台 | `http://127.0.0.1:3000` |
| `catch-doll-mini` | 正式小程序编译监听 | `catch-doll-mini\dist\dev\mp-weixin` |

启动完成后执行：

```bat
scripts\check-acceptance.bat
```

## 启动口径

- 后端验收启动优先使用 `catch-doll-server\target\catch-doll-server-1.0.0.jar`，并设置 `SPRING_PROFILES_ACTIVE=dev`。
- 验收启动不使用 `mvn spring-boot:run`，避免网络受限时下载 `spring-boot-maven-plugin` 导致失败或等待过久。
- 管理后台使用 `"D:\note js\npm.cmd" run dev -- --host 127.0.0.1`，避免 PowerShell 执行 `npm.ps1` 被策略拦截。
- 小程序使用 `"D:\note js\npm.cmd" run dev:mp-weixin`。
- 小程序正式验收目录固定为 `catch-doll-mini\dist\dev\mp-weixin`，不使用 `catch-doll-weixin`。

## 单独启动

也可以分别执行：

```bat
scripts\start-server-dev.bat
scripts\start-admin-dev.bat
scripts\start-mini-dev.bat
```

## 健康检查

`scripts\check-acceptance.bat` 会检查：

- `http://127.0.0.1:8080/api/category/tree`
- `http://127.0.0.1:3000`
- `catch-doll-mini\dist\dev\mp-weixin\app.json`

检查失败时，优先查看对应启动窗口：

- `catch-doll-server`：后端 `java -jar` 启动日志。
- `catch-doll-admin`：Vite dev server 输出。
- `catch-doll-mini`：UniApp `mp-weixin` 编译输出。

## 常见问题

| 问题 | 处理 |
| --- | --- |
| 后端提示 JAR 不存在 | 先确认 `catch-doll-server\target\catch-doll-server-1.0.0.jar` 存在；如需重新生成，再执行 `cd catch-doll-server && mvn -DskipTests package`。 |
| 后端启动很慢或 Maven 下载失败 | 验收入口不要使用 `mvn spring-boot:run`，直接执行 `scripts\start-acceptance.bat` 或 `scripts\start-server-dev.bat`。 |
| 管理后台打不开 `3000` | 查看 `catch-doll-admin` 窗口，确认 Vite 输出 `Local: http://127.0.0.1:3000/`。 |
| 小程序导入后提示根目录没有 `app.json` | 微信开发者工具应导入 `catch-doll-mini\dist\dev\mp-weixin`，不要导入仓库根目录或 `catch-doll-mini` 源码目录。 |
| 小程序请求 `127.0.0.1:8080` 失败 | 先确认 `scripts\check-acceptance.bat` 后端检查通过；微信开发者工具需开启“不校验合法域名、web-view、TLS 版本以及 HTTPS 证书”。 |
| 端口被占用 | 关闭旧的 `catch-doll-server`、`catch-doll-admin`、`catch-doll-mini` 窗口后重新执行启动脚本。 |
