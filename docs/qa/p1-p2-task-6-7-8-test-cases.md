# P1/P2 任务 6/7/8 测试用例与自动化契约建议

整理日期：2026-05-24  
整理角色：测试经理  
覆盖范围：商品发布质量校验与前台预览、首页装修结构化配置收尾、分类页高级筛选与排序

## 1. 测试目标

第三批验证聚焦后台运营配置到小程序前台展示的链路稳定性，确保：

- 商品发布前能拦截缺图、缺价格、缺库存、缺运费配置等低质量数据，上架前可预览前台卡片和详情首屏效果。
- 首页装修模块的配置保存、排序、复制、删除、显隐和小程序渲染一致，结构化内容不会因 JSON 异常或空数据造成白屏。
- 分类页支持搜索、类目切换、高级筛选和排序，筛选参数能透传到 `/goods/list` 并与后端分页结果一致。
- 后台、后端、小程序的接口联通和构建命令形成第三批交付门禁。

## 2. 参考基线

| 模块 | 当前可见基线 | 第三批重点 |
| --- | --- | --- |
| 后台商品 | `catch-doll-admin/src/views/goods/add.vue`、`edit.vue` 已有名称、类型、分类、价格、库存必填校验，保存走 `/goods/add`、`/goods/update` | 增加完整度、主图、运费、库存、上架状态校验；补前台预览入口和保存/上架拦截 |
| 后端商品 | `GoodsController` 支持 `/goods/list`、`/goods/detail`、`/goods/add`、`/goods/update`、`/goods/status`；列表支持价格、类型、成色、品牌、地域、设备配置和 `sortBy` | 固化保存、上架、列表筛选、排序和详情回显契约 |
| 首页装修 | `home-decoration` 后台支持组件库、预览、排序、显隐、复制、删除；`HomeModuleController` 支持 `/home/module/active/list/add/update/status/sort/copy/delete` | 收尾结构化配置字段、排序持久化、显隐发布、小程序渲染一致性 |
| 小程序首页 | `pages/index/index.vue` 已读取 `api.homeModules()` 并按 `moduleType` 渲染多类模块，无模块时有默认商品兜底 | 验证所有启用模块按排序渲染，隐藏/过期/空配置有兜底 |
| 分类页 | `pages/category/category.vue` 已支持类目树、关键词搜索、商品列表、快速加购；现有 `test:category` 只覆盖基础结构 | 增加价格区间、库存/认证/运费/设备类型筛选和综合/价格/销量排序契约 |

## 3. 测试数据准备

| 数据 | 要求 |
| --- | --- |
| 账号 | 管理员账号 1 个、商家账号 1 个、买家账号 1 个；商家仅能维护本店商品，管理员可维护全量配置 |
| 商品 G1 | 上架、库存充足、有主图、有固定运费、价格大于 0、分类有效 |
| 商品 G2 | 草稿或待上架，缺主图或图片 URL 失效 |
| 商品 G3 | 价格为 0 或库存为 0，用于保存和上架边界 |
| 商品 G4 | `freightType=3` 运费待确认，用于运费展示和下单链路 |
| 商品 G5 | 二手设备，带 `conditionGrade`、品牌、地域、设备类型、认证标签 |
| 首页模块 | 至少准备 `HERO`、`IMAGE_AD`、`SEARCH_BAR`、`GOODS_GRID`、`CATEGORY_NAV`、`COUPON`、`RICH_TEXT`，并包含显示、隐藏、过期三类状态 |
| 分类数据 | 至少 3 个一级分类、5 个叶子分类；每个叶子分类至少 3 个在售商品，覆盖不同价格、库存、运费、认证和设备类型 |

## 4. 核心测试用例

### 4.1 任务 6：商品发布质量校验与前台预览

| ID | 场景 | 前置条件 | 步骤 | 预期结果 | 类型 |
| --- | --- | --- | --- | --- | --- |
| T6-01 | 新增商品基础必填校验 | 管理员进入新增商品页 | 清空商品名称、商品类型、分类、价格、库存后点击提交 | 页面阻止提交，字段级提示明确；不调用 `/goods/add` | 手工/契约 |
| T6-02 | 价格合法性 | 商品价格为空、0、负数、非数字分别测试 | 点击保存草稿或提交 | 价格为空、负数必须拦截；若允许 0 元必须明确为运营特例，否则不可上架 | 手工 |
| T6-03 | 库存合法性 | 库存为空、0、负数、小数分别测试 | 点击保存和上架 | 空值、负数、小数拦截；库存为 0 可保存草稿但不可上架 | 手工/联调 |
| T6-04 | 主图完整度校验 | 商品 `images` 为空 | 点击保存后尝试上架 | 可保存草稿时需提示完整度不足；上架必须阻止并提示“请配置商品主图” | 手工 |
| T6-05 | 主图 URL 格式和多图顺序 | 配置多个逗号分隔图片 URL，混入空格和无效 URL | 保存后打开编辑和预览 | 图片地址被规范化；预览首图取第一张有效图；无效图有占位，不影响保存其他字段 | 手工 |
| T6-06 | 运费配置缺失拦截 | 商品未配置 `freightType` 或运费模板/固定金额 | 点击上架 | 系统阻止上架并提示运费配置缺失；不会把低质量商品暴露到小程序列表 | 联调 |
| T6-07 | 运费待确认商品保存 | 商品 `freightType=3` | 保存并预览 | 前台卡片和详情预览展示“运费待确认”；确认订单链路应延续待确认运费逻辑 | 回归 |
| T6-08 | 二手设备字段完整度 | `goodsType=3`，缺成色或使用时长 | 保存并尝试上架 | 完整度检查提示缺成色/使用时长；上架策略按需求拦截或降级为警告且留痕 | 手工 |
| T6-09 | 前台预览入口 | 商品新增或编辑页存在预览入口 | 填写商品名、价格、库存、主图、运费后点击预览 | 预览展示小程序商品卡片/详情首屏关键字段：图、标题、价格、库存、运费、认证、购买态 | 手工 |
| T6-10 | 预览不落库 | 未保存商品点击预览 | 修改标题和价格，只打开预览，不提交 | 预览使用当前表单数据；关闭预览后列表和接口详情无未保存数据 | 手工/契约 |
| T6-11 | 保存后详情回显 | 保存完整商品 | 调用 `/goods/detail?id={id}` 并打开编辑页 | 接口字段与编辑页回显一致；图片、价格、库存、运费、认证字段不丢失 | 接口 |
| T6-12 | 上架状态切换校验 | 商品缺主图或库存为 0 | 在商品列表点击上架 | `/goods/status` 不应让不完整商品变为 `status=1`；若后端暂未拦截，记录为高风险缺口 | 联调 |
| T6-13 | 商家数据权限 | 商家账号访问他店商品 | 尝试编辑、删除、上下架他店商品 | 返回 403 或业务拒绝；本店商品可正常维护 | 接口/安全 |
| T6-14 | 小程序列表可见性 | G1 上架，G2/G3 未上架或完整度不足 | 打开首页、分类页、搜索页 | 仅展示 `status=1` 且质量达标商品；草稿/下架/未达标商品不出现在前台 | E2E |
| T6-15 | 异常保存恢复 | 模拟 `/goods/add` 或 `/goods/update` 失败 | 点击提交 | 页面保留用户已填内容，错误提示可恢复，不跳回列表，不出现重复商品 | 手工 |

### 4.2 任务 7：首页装修结构化配置收尾

| ID | 场景 | 前置条件 | 步骤 | 预期结果 | 类型 |
| --- | --- | --- | --- | --- | --- |
| T7-01 | 新增结构化模块 | 管理员进入首页装修 | 新增 `IMAGE_AD`、`GOODS_GRID`、`CATEGORY_NAV`，填写结构化内容并保存 | 调用 `/home/module/add` 成功；列表展示模块类型、标题、排序、显示状态 | 手工/接口 |
| T7-02 | JSON 合法性校验 | 内容 JSON 输入非法字符串 | 点击保存 | 页面阻止保存并提示“请输入合法 JSON”；不调用保存接口 | 契约 |
| T7-03 | 图片广告必填校验 | `IMAGE_AD` 缺 `imageUrl` 且无 `items` | 点击保存 | 阻止保存，提示图片广告需要配置图片或 items | 手工/契约 |
| T7-04 | 商品组空数据校验 | `GOODS_GRID` 未选择商品且无筛选条件 | 点击保存或发布 | 阻止发布或给出明确兜底策略；小程序不得渲染空白大块 | 手工 |
| T7-05 | 优惠券/活动失效校验 | 配置已过期优惠券或活动 | 保存并预览/发布 | 发布前提示失效依赖；已发布模块在小程序端隐藏或展示空态，不白屏 | 联调 |
| T7-06 | 拖拽排序持久化 | 至少 4 个模块 | 拖拽第 4 个到第 1 个，刷新页面 | 调用 `/home/module/sort`，刷新后排序不丢失；`/home/module/active` 按 sort 升序返回 | 回归 |
| T7-07 | 上移下移排序 | 至少 3 个模块 | 点击上移/下移并刷新 | 预览、图层、表格顺序一致；边界模块按钮禁用或无副作用 | 手工 |
| T7-08 | 显隐状态 | 一个显示模块、一个隐藏模块 | 切换隐藏并打开小程序首页 | `/home/module/status` 成功；隐藏模块不出现在 `/active` 和小程序首页 | 联调 |
| T7-09 | 定时生效 | 配置未来开始、已过期、当前有效模块 | 调用 `/home/module/active` | 仅当前有效且 `status=1` 的模块返回 | 接口 |
| T7-10 | 复制模块 | 选择已有模块点击复制 | 检查列表和预览 | 生成新 `moduleCode` 和副本标题；内容一致；排序相邻或符合规则 | 手工 |
| T7-11 | 删除确认 | 选择模块点击删除后取消/确认 | 分别验证 | 取消不调用删除；确认后模块从列表、预览、`/active` 消失 | 手工/接口 |
| T7-12 | 预览与图层联动 | 点击手机预览第 2 个模块，再点图层第 3 个模块 | 查看右侧属性面板 | 当前选中态、属性面板、预览高亮一致 | 手工 |
| T7-13 | 小程序首页渲染 | 发布多类型模块 | 打开 `pages/index/index` | 按排序渲染对应 `moduleType`；图片、商品、分类、富文本、搜索模块展示稳定 | E2E |
| T7-14 | 首页无模块兜底 | 禁用所有模块 | 打开小程序首页 | 走默认推荐商品兜底；页面可搜索、可进入商品详情，不白屏 | 回归 |
| T7-15 | 接口权限 | 未登录/买家/管理员分别调用管理接口 | 调用 `/list/add/update/status/sort/delete` | 管理接口要求管理员；`/active` 可匿名读取 | 接口/安全 |

### 4.3 任务 8：分类页高级筛选与排序

| ID | 场景 | 前置条件 | 步骤 | 预期结果 | 类型 |
| --- | --- | --- | --- | --- | --- |
| T8-01 | 类目树加载 | 后端存在多级分类 | 打开分类页 | 调用 `/category/tree`；左侧类目展开/扁平展示稳定；默认选中首个有效类目 | 手工 |
| T8-02 | 类目切换 | 每个类目有不同商品 | 点击不同类目 | 调用 `/goods/list?categoryId=...&status=1`；商品列表随类目刷新，不混入上一类目缓存 | 联调 |
| T8-03 | 关键词搜索 | 当前类目下存在目标商品 | 输入关键词并搜索 | 请求携带 `keyword` 和当前 `categoryId`；仅返回名称匹配商品 | 联调 |
| T8-04 | 清空搜索 | 已输入关键词且列表为空 | 点击清空搜索 | `keyword` 清空并重新加载当前类目商品 | 手工 |
| T8-05 | 价格区间筛选 | 商品覆盖多个价格段 | 设置 `minPrice`、`maxPrice` | 请求参数正确；返回商品价格均在区间内；非法区间提示修正 | 接口/手工 |
| T8-06 | 商品类型筛选 | 存在新机、配件、二手商品 | 选择 `goodsType` | 请求携带 `goodsType`；列表只展示对应类型 | 联调 |
| T8-07 | 成色筛选 | 存在二手商品成色字段 | 选择 `conditionGrade` | 请求携带 `conditionGrade`；非二手商品不误入结果 | 接口 |
| T8-08 | 品牌和地域筛选 | 商品带品牌、省市 | 选择品牌、省份、城市 | 请求携带 `brand/province/city`；结果与筛选项一致；切换省份清空城市 | 手工/接口 |
| T8-09 | 设备配置筛选 | 商品带设备类型、灯光、控制系统、爪力调节 | 选择 `deviceType/hasLights/controlSystem/clawAdjust` | 请求参数正确；返回商品字段满足条件 | 接口 |
| T8-10 | 运费筛选建议 | 商品覆盖固定运费、待确认运费 | 选择运费类型 | 若后端已支持，透传 `freightType` 并校验结果；若未支持，记录接口缺口，不只做前端假筛选 | 契约 |
| T8-11 | 认证筛选建议 | 商品覆盖有/无认证标签 | 选择认证筛选 | 若后端已支持，透传认证参数并校验结果；若未支持，记录接口缺口 | 契约 |
| T8-12 | 综合排序 | 商品有销量、浏览量、创建时间 | 选择综合排序 | 请求 `sortBy=comprehensive`；后端按销量、浏览量、创建时间降序组合排序 | 接口 |
| T8-13 | 价格升降序 | 商品价格不同 | 分别选择价格升序/降序 | 请求 `sortBy=price_asc/price_desc`；列表价格单调递增/递减 | 接口/手工 |
| T8-14 | 销量排序 | 商品销量不同 | 选择销量排序 | 请求 `sortBy=sales`；列表按销量降序 | 接口 |
| T8-15 | 筛选组合与分页 | 设置类目、关键词、价格、类型、排序 | 滚动加载或翻页 | 后续页保留所有筛选和排序参数；不会重复或漏商品 | E2E |
| T8-16 | 快速加购约束 | 筛选结果含库存 0 或下架商品 | 点击加购 | 无库存/下架不可加购；有库存商品调用 `/cart/add` 且购物车角标刷新 | 回归 |
| T8-17 | 空结果兜底 | 设置无匹配筛选组合 | 查看空态 | 展示热门搜索、清空筛选、重新加载入口；不会保留错误数量 | 手工 |
| T8-18 | 接口失败恢复 | 模拟 `/goods/list` 失败 | 切换筛选或排序 | 展示可恢复错误态；保留筛选条件；重试成功后列表恢复 | 手工 |

## 5. 接口联通检查

| 接口 | 验证点 |
| --- | --- |
| `GET /api/goods/list` | 支持 `categoryId`、`goodsType`、`keyword`、`status`、`minPrice`、`maxPrice`、`conditionGrade`、`brand`、`province`、`city`、`deviceType`、`hasLights`、`controlSystem`、`clawAdjust`、`sortBy`；默认仅返回上架商品 |
| `GET /api/goods/detail` | 商品保存后字段完整回显；详情访问增加浏览量但不改变业务字段 |
| `POST /api/goods/add` | 需要商家或管理员；新增默认 `status=0`、`sales=0`、`viewCount=0` |
| `PUT /api/goods/update` | 需要商品归属权限；更新不得篡改 `shopId` |
| `PUT /api/goods/status` | 需要商品归属权限；建议补完整度校验后才允许上架 |
| `GET /api/home/module/active` | 匿名可读；只返回显示、未过期、已开始模块；按 `sort`、`id` 升序 |
| `GET /api/home/module/list` | 管理员可按 `moduleType/status` 查询；按 `sort` 升序 |
| `POST/PUT /api/home/module/add/update` | 管理员可保存；`moduleType` 必填，`contentJson` 默认 `{}` |
| `PUT /api/home/module/status` | 管理员可切换显隐；隐藏后不进入 `/active` |
| `PUT /api/home/module/sort` | 管理员可批量排序；空 items 或格式错误返回业务错误 |

## 6. 自动化契约建议

建议以源码契约脚本为第一层门禁，接口测试和手工验收为第二层。契约脚本不替代真实 WeChat DevTools 验收，但能防止结构性回归。

| 脚本 | 建议命令 | 覆盖契约 |
| --- | --- | --- |
| `catch-doll-admin/scripts/verify-goods-publish-quality-contract.js` | `npm run test:goods-publish-quality` | 校验商品新增/编辑页存在完整度检查、主图/库存/价格/运费上架拦截、前台预览入口、保存失败恢复、`addGoods/updateGoods/updateGoodsStatus` 调用 |
| `catch-doll-admin/scripts/verify-home-decoration-structured-contract.js` | `npm run test:home-decoration-structured` | 校验组件结构化配置、JSON 校验、模块必填规则、排序持久化、显隐、复制、删除确认、手机预览与图层联动 |
| 扩展 `catch-doll-admin/scripts/verify-home-decoration-contract.js` | 继续使用 `npm run test:home-decoration` | 增加 `sortHomeModules`、`updateHomeModuleStatus`、`validateModuleConfig`、营销/商品/富文本模块必填断言 |
| 扩展 `catch-doll-mini/scripts/verify-home-decoration-contract.js` | 继续使用 `npm run test:home-decoration` | 校验小程序首页支持所有已发布模块、隐藏模块不渲染、无模块 fallback、商品组空数据兜底 |
| 扩展 `catch-doll-mini/scripts/verify-category-contract.js` | 继续使用 `npm run test:category` | 校验分类页筛选状态、价格区间、商品类型、品牌地域、设备配置、排序参数、空态清筛选入口、加购约束 |
| `catch-doll-server/src/test/java/.../GoodsListFilterContractTest.java` | `mvn -q -Dtest=GoodsListFilterContractTest test` | 使用 H2/Mock 数据验证 `/goods/list` 的筛选和排序组合 |
| `catch-doll-server/src/test/java/.../HomeModuleContractTest.java` | `mvn -q -Dtest=HomeModuleContractTest test` | 验证 `/home/module/active` 的状态、时间窗、排序和管理权限 |

建议补充 `package.json` 脚本：

```json
{
  "scripts": {
    "test:goods-publish-quality": "node scripts/verify-goods-publish-quality-contract.js",
    "test:home-decoration-structured": "node scripts/verify-home-decoration-structured-contract.js",
    "test:batch3-admin": "npm run test:goods-publish-quality && npm run test:home-decoration && npm run test:home-decoration-structured",
    "test:batch3-mini": "npm run test:home-decoration && npm run test:category"
  }
}
```

## 7. 构建与验证命令

第三批开发完成后建议按以下顺序执行：

```powershell
cd catch-doll-admin
npm run test:home-decoration
npm run test:goods-publish-quality
npm run test:home-decoration-structured
npm run build
```

```powershell
cd catch-doll-mini
npm run test:home-decoration
npm run test:category
npm run build:mp-weixin
```

```powershell
cd catch-doll-server
mvn test
mvn -q -DskipTests package
```

接口联通建议在后端启动后执行：

```powershell
cd catch-doll-server
mvn spring-boot:run
```

然后用管理员、商家、匿名三类身份分别验证 `/api/goods/*` 和 `/api/home/module/*` 的权限、状态码和返回结构。

## 8. 通过口径

- 商品未达到发布完整度时不得上架；已上架商品必须能在小程序前台稳定展示图、价、库存、运费和购买状态。
- 前台预览必须使用当前表单数据，且不能污染已保存商品数据。
- 首页装修保存、排序、显隐、复制、删除后，后台预览、`/home/module/active` 和小程序首页展示一致。
- 分类页筛选和排序必须由接口参数驱动；未接入的高级筛选项不得只做前端假筛选，应记录为接口契约缺口。
- 后台、小程序、后端构建命令必须通过；如测试环境依赖数据库、Redis 或微信开发者工具，应在测试报告中记录实际环境和跳过原因。
