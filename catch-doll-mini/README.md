# 抓娃娃商城小程序端（UniApp）

`catch-doll-mini/` 是当前正式小程序交付线。新增页面、接口联调、构建验收和 CI 校验均以本目录为准。

## 开发与构建

```bash
npm install
npm run dev:mp-weixin
```

发布构建：

```bash
npm run build:mp-weixin
```

编译产物目录：

- 开发模式：`dist/dev/mp-weixin`
- 发布构建：`dist/build/mp-weixin`

微信开发者工具需要打开编译产物目录，而不是源代码目录。

## 接口配置

小程序接口地址通过环境变量或运行时配置提供：

- 构建环境变量：`VITE_API_BASE_URL`
- 微信小程序 extConfig：`apiBaseUrl`
- 本地缓存：`apiBaseUrl`

如果未配置接口地址，前端会提示“请先配置接口地址”，避免把本地调试地址误带入生产包。

## 本地联调

本地联调 `localhost` 或局域网服务时，需要在微信开发者工具中开启：

- 不校验合法域名、web-view（业务域名）、TLS 版本以及 HTTPS 证书

生产环境必须配置 HTTPS 合法域名，不应依赖开发者工具豁免。
