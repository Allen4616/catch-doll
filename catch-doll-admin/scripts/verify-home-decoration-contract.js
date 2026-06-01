import fs from 'node:fs'
import path from 'node:path'
import { fileURLToPath } from 'node:url'

const __dirname = path.dirname(fileURLToPath(import.meta.url))
const projectRoot = path.resolve(__dirname, '..')
const read = (relativePath) => fs.readFileSync(path.join(projectRoot, relativePath), 'utf8')

const apiSource = read('src/api/homeModule.js')
const routeSource = read('src/router/index.js')
const layoutSource = read('src/views/layout/index.vue')
const pageSource = read('src/views/home-decoration/index.vue')
const phase34ModuleTypes = [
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

const checks = [
  {
    name: 'home module api exposes active list and crud endpoints',
    pass: apiSource.includes("url: '/home/module/active'") &&
      apiSource.includes("url: '/home/module/list'") &&
      apiSource.includes("url: '/home/module/add'") &&
      apiSource.includes("url: '/home/module/update'") &&
      apiSource.includes("url: '/home/module/delete'")
  },
  {
    name: 'admin route and menu expose home decoration page',
    pass: routeSource.includes("path: '/home-decoration'") &&
      routeSource.includes("HomeDecoration") &&
      layoutSource.includes('首页装修')
  },
  {
    name: 'decoration page supports standard module types including video and goods grid',
    pass: pageSource.includes('VIDEO') &&
      pageSource.includes('GOODS_GRID') &&
      pageSource.includes('BANNER') &&
      pageSource.includes('NOTICE') &&
      pageSource.includes('CATEGORY_NAV')
  },
  {
    name: 'decoration page edits content json sort and status',
    pass: pageSource.includes('contentJson') &&
      pageSource.includes('form.sort') &&
      pageSource.includes('form.status') &&
      pageSource.includes('saveModule')
  },
  {
    name: 'decoration page filters the component library by componentKeyword',
    pass: pageSource.includes('componentKeyword') &&
      pageSource.includes('filteredComponentGroups')
  },
  {
    name: 'decoration page supports layer drag drop and reorder controls',
    pass: pageSource.includes('dragstart') &&
      pageSource.includes('drop') &&
      pageSource.includes('moveModule') &&
      pageSource.includes('copyModule')
  },
  {
    name: 'decoration page validates module content before save',
    pass: pageSource.includes('validateModuleConfig') &&
      pageSource.includes('videoUrl') &&
      pageSource.includes('imageUrl') &&
      pageSource.includes('activityId') &&
      pageSource.includes('couponId')
  },
  {
    name: 'decoration page exposes Phase 3/4 module types',
    pass: phase34ModuleTypes.every((type) => pageSource.includes(type))
  }
]

const failures = checks.filter((check) => !check.pass)

if (failures.length > 0) {
  for (const failure of failures) {
    console.error(`FAIL ${failure.name}`)
  }
  process.exit(1)
}

console.log(`Validated ${checks.length} home decoration admin contract checks.`)
