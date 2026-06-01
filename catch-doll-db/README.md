# 数据库脚本治理

`catch-doll-db/` 存放数据库初始化和升级脚本。当前采用“脚本清单 + checksum + 自动校验”的迁移工具化门禁，确保执行顺序、文件存在性、内容哈希和未登记 SQL 都能被本地与 CI 重复验证。

## 执行顺序

脚本执行顺序以 `migration-manifest.json` 为准：

1. `init.sql`
2. `upgrade_goods_fields.sql`
3. `upgrade_group_buy.sql`
4. `upgrade_points_goods.sql`
5. `upgrade_seckill.sql`
6. `upgrade_v2_phase1.sql`
7. `upgrade_home_module.sql`

## 本地校验

```bash
node validate-migration-manifest.js
```

机器可读输出：

```bash
node validate-migration-manifest.js --json
```

## 角色视角

- PM 看结论：输出中的 `PM summary` 说明当前是否允许进入后端测试和预发库演练。
- 开发看失败脚本：输出中的 `Failed`、`Script order`、checksum 期望/实际值用于定位缺失、乱序、重复或篡改脚本。
- 测试看复现命令：输出中的 `QA command` 固定为可复现命令，便于测试报告引用。

## 变更规则

- 已登记脚本原则上不做静默修改；确需修正时，必须说明原因并同步更新 `migration-manifest.json` 的 `sha256`。
- 新增升级脚本必须追加到 `migration-manifest.json`，不得插入到已发布脚本之前。
- 脚本文件名应表达业务含义；后续如引入 Flyway 或 Liquibase，再迁移为 `V{version}__{description}.sql` 命名。
- 生产环境执行前必须先在预发库验证，并记录执行时间、执行人和回滚方案。

## 当前边界

当前不直接连接生产库执行迁移，也不替代预发库演练。该工具负责阻断漏登记、乱序、checksum 不一致和未纳入管理的 SQL 文件；真实数据库执行状态、回滚脚本和运行时字符集仍需在集成环境验证。
