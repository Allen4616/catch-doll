import fs from 'node:fs'
import path from 'node:path'
import { fileURLToPath } from 'node:url'

const __dirname = path.dirname(fileURLToPath(import.meta.url))
const projectRoot = path.resolve(__dirname, '..')

const read = (relativePath) => fs.readFileSync(path.join(projectRoot, relativePath), 'utf8')

const pages = [
  {
    name: 'notice',
    path: 'src/views/notice/index.vue',
    keywords: ['影响范围', '小程序首页公告模块', '公告列表', '消息中心系统通知', '发布状态', '最后修改', '暂无记录', '删除后首页公告栏将不再展示']
  },
  {
    name: 'banner',
    path: 'src/views/banner/index.vue',
    keywords: ['影响范围', '小程序首页轮播', '活动入口', '商品跳转入口', '发布状态', '最后修改', '暂无记录', '删除后首页轮播将移除该图片和跳转']
  },
  {
    name: 'home-decoration',
    path: 'src/views/home-decoration/index.vue',
    keywords: ['影响范围', '小程序首页模块', '发布版本', '未发布修改', '发布状态', '最后修改', '暂无记录', '删除后小程序首页将移除该模块']
  },
  {
    name: 'category',
    path: 'src/views/category/index.vue',
    keywords: ['影响范围', '小程序分类页', '首页分类导航', '商品筛选条件', '发布状态', '最后修改', '暂无记录', '删除后分类页和筛选项将不再展示']
  },
  {
    name: 'freight-template',
    path: 'src/views/freight-template/index.vue',
    keywords: ['影响范围', '小程序确认订单', '商品详情运费说明', '商家确认运费', '发布状态', '最后修改', '暂无记录', '删除后使用该模板的商品和订单运费规则会受影响']
  },
  {
    name: 'certification',
    path: 'src/views/certification/index.vue',
    keywords: ['影响范围', '小程序商品详情', '平台已验标签', '商家认证申请', '发布状态', '最后修改', '暂无记录', '通过后商品详情会展示平台已验标签']
  }
]

const commonKeywords = [
  '影响位置',
  '影响用户',
  '生效规则',
  '缓存提示',
  '风险提示',
  '前台位置',
  '审计信息'
]

const checks = pages.flatMap((page) => {
  const source = read(page.path)
  return [
    {
      name: `${page.name} exposes page-level impact contract`,
      pass: commonKeywords.every((keyword) => source.includes(keyword))
    },
    {
      name: `${page.name} exposes module-specific impact copy and audit fallback`,
      pass: page.keywords.every((keyword) => source.includes(keyword))
    },
    {
      name: `${page.name} exposes row-level frontend location`,
      pass: source.includes('前台位置') && source.includes('el-table-column')
    },
    {
      name: `${page.name} includes risk wording for destructive actions`,
      pass: source.includes('删除后') || source.includes('停用后') || source.includes('隐藏后') || source.includes('通过后') || source.includes('拒绝后')
    }
  ]
})

const packageSource = read('package.json')
checks.push({
  name: 'package exposes config impact contract command',
  pass: packageSource.includes('"test:config-impact": "node scripts/verify-config-impact-contract.js"')
})

const failures = checks.filter((check) => !check.pass)

if (failures.length > 0) {
  for (const failure of failures) {
    console.error(`FAIL ${failure.name}`)
  }
  process.exit(1)
}

console.log(`Validated ${checks.length} config impact admin contract checks.`)
