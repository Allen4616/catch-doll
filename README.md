# 抓娃娃商城

二手抓娃娃机交易平台，采用平台联营模式，包含管理后台、UniApp 微信小程序端、Spring Boot 后端服务和数据库脚本。

## 项目结构

```text
catch-doll/
├── catch-doll-admin/        # PC 管理后台（Vue 3 + Element Plus）
├── catch-doll-mini/         # 正式小程序交付线（UniApp Vue 3 + Vite + TypeScript + Pinia）
├── catch-doll-server/       # 后端服务（Spring Boot）
└── catch-doll-db/           # 数据库初始化和升级脚本
```

## 技术栈

- 后端：Spring Boot 3.x + MyBatis Plus + MySQL + Redis
- 管理后台：Vue 3 + Element Plus + Vite
- 小程序端：UniApp（Vue 3 + Vite + TypeScript + Pinia）
- 数据存储：MySQL 8.0 + Redis

## 快速开始

### 后端

```bash
cd catch-doll-server
mvn spring-boot:run
```

### 管理后台

```bash
cd catch-doll-admin
npm install
npm run dev
```

### 小程序端

```bash
cd catch-doll-mini
npm install
npm run dev:mp-weixin
```

微信开发者工具应打开编译产物目录：

- 开发模式：`catch-doll-mini/dist/dev/mp-weixin`
- 发布构建：`catch-doll-mini/dist/build/mp-weixin`

本地联调后端 `http://localhost:8080` 时，需要在微信开发者工具中开启“不校验合法域名、web-view（业务域名）、TLS 版本以及 HTTPS 证书”。

## 交付约定

当前正式小程序交付线为 `catch-doll-mini/`。后续小程序需求、缺陷修复、构建验收和 CI 校验均以该目录为准。

`catch-doll-weixin/` 已退出交付线。后续小程序开发、联调、测试和微信开发者工具导入均以 `catch-doll-mini/` 及其编译产物为准。
