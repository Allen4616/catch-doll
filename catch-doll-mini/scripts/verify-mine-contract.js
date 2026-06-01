import fs from 'node:fs'
import path from 'node:path'
import { fileURLToPath } from 'node:url'

const __dirname = path.dirname(fileURLToPath(import.meta.url))
const miniRoot = path.resolve(__dirname, '..')

function read(file) {
  return fs.readFileSync(file, 'utf8')
}

function exists(file) {
  return fs.existsSync(file)
}

function pageFile(pagePath) {
  return path.join(miniRoot, 'src', `${pagePath}.vue`)
}

const pagesJsonPath = path.join(miniRoot, 'src/pages.json')
const mineVuePath = pageFile('pages/mine/mine')

let pagesConfig
try {
  pagesConfig = JSON.parse(read(pagesJsonPath))
} catch (error) {
  console.error(`FAIL pages.json is valid JSON: ${error.message}`)
  process.exit(1)
}

const registeredPages = new Set((pagesConfig.pages || []).map((page) => page.path))
const tabItems = pagesConfig.tabBar?.list || []
const mineSource = exists(mineVuePath) ? read(mineVuePath) : ''
const navigateTargets = [...mineSource.matchAll(/uni\.navigateTo\(\s*\{\s*url:\s*['"`]([^'"`]+)['"`]/g)]
  .map((match) => match[1].replace(/^\//, '').split('?')[0])

const requiredRegisteredRoutes = [
  'pages/order/list',
  'pages/address/list',
  'pages/cart/cart',
  'pages/refund/apply',
  'pages/login/login'
]

const requiredMineEntries = [
  '我的订单',
  '全部订单',
  '待付款',
  '待发货',
  '待收货',
  '售后',
  '收货地址',
  '购物车',
  '优惠券',
  '消息',
  '积分',
  '客服'
]

const checks = [
  {
    name: 'mine page file exists',
    pass: exists(mineVuePath)
  },
  {
    name: 'pages.json registers pages/mine/mine',
    pass: registeredPages.has('pages/mine/mine')
  },
  {
    name: 'tabBar points the fourth tab to mine with normal Chinese text',
    pass: tabItems.length === 4 &&
      tabItems[3]?.pagePath === 'pages/mine/mine' &&
      tabItems[3]?.text === '我的' &&
      tabItems.map((item) => item.text).join(',') === '首页,分类,购物车,我的'
  },
  {
    name: 'pages.json keeps existing target routes registered',
    pass: requiredRegisteredRoutes.every((route) => registeredPages.has(route))
  },
  {
    name: 'mine page contains required account, order and service entries',
    pass: requiredMineEntries.every((entry) => mineSource.includes(entry))
  },
  {
    name: 'mine page routes existing entries to current pages',
    pass: [
      '/pages/order/list',
      '/pages/order/list?status=0',
      '/pages/order/list?status=1',
      '/pages/order/list?status=2',
      '/pages/order/list?status=5',
      '/pages/address/list',
      '/pages/cart/cart',
      '/pages/login/login'
    ].every((target) => mineSource.includes(target))
  },
  {
    name: 'mine after-sales entry does not open refund apply without order context',
    pass: mineSource.includes('/pages/order/list?status=5') &&
      !mineSource.includes("uni.navigateTo({ url: '/pages/refund/apply' })") &&
      !mineSource.includes('uni.navigateTo({ url: "/pages/refund/apply" })')
  },
  {
    name: 'mine page uses user-facing after-sales and support copy',
    pass: mineSource.includes("label: '售后/退款'") &&
      mineSource.includes('售后进度') &&
      !mineSource.includes('入口已安全展示') &&
      !mineSource.includes('不会跳转到不存在页面')
  },
  {
    name: 'unimplemented entries use feedback instead of missing route navigation',
    pass: ['优惠券', '消息', '积分', '客服'].every((entry) => {
      const entryIndex = mineSource.indexOf(entry)
      if (entryIndex === -1) return false
      const nextNavigate = mineSource.indexOf('uni.navigateTo', entryIndex)
      const nextToast = mineSource.indexOf('showComingSoon', entryIndex)
      return nextToast !== -1 && (nextNavigate === -1 || nextToast < nextNavigate)
    })
  },
  {
    name: 'mine page never navigateTo routes missing from pages.json',
    pass: navigateTargets.every((target) => registeredPages.has(target))
  }
]

const failures = checks.filter((check) => !check.pass)

if (failures.length > 0) {
  for (const failure of failures) {
    console.error(`FAIL ${failure.name}`)
  }
  process.exit(1)
}

console.log(`Validated ${checks.length} mini-program mine page contract checks.`)
