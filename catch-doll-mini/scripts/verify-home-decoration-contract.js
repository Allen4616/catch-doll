import fs from 'node:fs'
import path from 'node:path'
import { fileURLToPath } from 'node:url'

const __dirname = path.dirname(fileURLToPath(import.meta.url))
const projectRoot = path.resolve(__dirname, '..')
const read = (relativePath) => fs.readFileSync(path.join(projectRoot, relativePath), 'utf8')

const apiSource = read('src/utils/api.js')
const indexSource = read('src/pages/index/index.vue')

const advancedModuleTypes = [
  'TITLE_TEXT',
  'IMAGE_AD',
  'DIVIDER',
  'SEARCH_BAR',
  'GOODS_GROUP',
  'COUPON',
  'LIMITED_DISCOUNT',
  'GROUP_BUY',
  'RICH_TEXT',
  'CONTENT_CARD',
  'FANS_GROWTH',
  'PERSONAL_RECOMMEND',
  'SECKILL',
  'LIVE',
  'MEMBER_CARD',
  'CUSTOM_FORM',
  'STORE_SERVICE'
]

const marketingModuleTypes = [
  'COUPON',
  'LIMITED_DISCOUNT',
  'GROUP_BUY',
  'SECKILL',
  'LIVE',
  'MEMBER_CARD',
  'FANS_GROWTH'
]

const requiredMiniModuleTypes = [
  'IMAGE_AD',
  'VIDEO',
  'NOTICE',
  'SEARCH_BAR',
  'GOODS_LIST',
  'GOODS_GRID',
  'GOODS_GROUP',
  'CATEGORY_NAV',
  'COUPON',
  'GROUP_BUY',
  'SECKILL',
  'PERSONAL_RECOMMEND'
]

const checks = [
  {
    name: 'mini api exposes home decoration active modules endpoint',
    pass: apiSource.includes("homeModules") && apiSource.includes("url: '/home/module/active'")
  },
  {
    name: 'home page loads and renders backend modules',
    pass: indexSource.includes('homeModules') &&
      indexSource.includes('homeModules.value') &&
      indexSource.includes('module.moduleType')
  },
  {
    name: 'home page supports video banner notice goods and category modules',
    pass: indexSource.includes("module.moduleType === 'VIDEO'") &&
      indexSource.includes('<video') &&
      indexSource.includes("module.moduleType === 'BANNER'") &&
      indexSource.includes("module.moduleType === 'NOTICE'") &&
      indexSource.includes("module.moduleType === 'GOODS_GRID'") &&
      indexSource.includes("module.moduleType === 'CATEGORY_NAV'")
  },
  {
    name: 'home page keeps fallback goods list when no backend modules exist',
    pass: indexSource.includes('fallbackHome') && indexSource.includes('loadGoods')
  },
  {
    name: 'home page safely accepts contentJson as string or object',
    pass: indexSource.includes('typeof rawContent === \'string\'') &&
      indexSource.includes('typeof rawContent === \'object\'') &&
      indexSource.includes('return { ...rawContent }')
  },
  {
    name: 'home page filters enabled modules and applies sort ordering on client',
    pass: indexSource.includes('normalizeHomeModules') &&
      indexSource.includes('Number(module.status ?? 1) === 1') &&
      indexSource.includes('Number(left.sort ?? left.sortNo ?? 0)')
  },
  {
    name: 'home page isolates invalid modules so one bad module cannot blank the page',
    pass: indexSource.includes('normalizeHomeModule') &&
      indexSource.includes('isSupportedModuleType') &&
      indexSource.includes('module.__content')
  },
  {
    name: 'home page supports phase 3 and 4 advanced module types',
    pass: advancedModuleTypes.every((type) => indexSource.includes(`module.moduleType === '${type}'`))
  },
  {
    name: 'home page supports required structured decoration module aliases',
    pass: requiredMiniModuleTypes.every((type) => indexSource.includes(`module.moduleType === '${type}'`))
  },
  {
    name: 'home page marketing modules use shared rendering data helpers',
    pass: marketingModuleTypes.every((type) => indexSource.includes(`module.moduleType === '${type}'`)) &&
      indexSource.includes('moduleItems') &&
      indexSource.includes('moduleMarketingItems') &&
      indexSource.includes('moduleCoupons')
  },
  {
    name: 'home page search module reuses keyword and loadGoods',
    pass: indexSource.includes("module.moduleType === 'SEARCH_BAR'") &&
      indexSource.includes('v-model="keyword"') &&
      indexSource.includes('@confirm="loadGoods"') &&
      indexSource.includes('@click="loadGoods"')
  },
  {
    name: 'home page goods modules can reuse content goods or fallback goods list',
    pass: indexSource.includes("module.moduleType === 'GOODS_GROUP'") &&
      indexSource.includes("module.moduleType === 'PERSONAL_RECOMMEND'") &&
      indexSource.includes('content.goods?.length') &&
      indexSource.includes('goods.value.slice')
  },
  {
    name: 'home page invalid decoration links show toast instead of silent failure',
    pass: indexSource.includes('showInvalidLinkToast') &&
      indexSource.includes("uni.showToast({ title: '暂不支持该跳转'") &&
      indexSource.includes('isSafeMiniProgramPath')
  },
  {
    name: 'home page advanced modules include empty fallback keywords',
    pass: ['暂无活动', '暂无优惠券', '暂无内容', '即将开放'].every((keyword) => indexSource.includes(keyword))
  }
]

const failures = checks.filter((check) => !check.pass)

if (failures.length > 0) {
  for (const failure of failures) {
    console.error(`FAIL ${failure.name}`)
  }
  process.exit(1)
}

console.log(`Validated ${checks.length} mini-program home decoration contract checks.`)
