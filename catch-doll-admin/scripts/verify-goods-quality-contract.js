import fs from 'node:fs'
import path from 'node:path'
import { fileURLToPath } from 'node:url'

const __dirname = path.dirname(fileURLToPath(import.meta.url))
const root = path.resolve(__dirname, '..')

const files = {
  add: path.join(root, 'src/views/goods/add.vue'),
  edit: path.join(root, 'src/views/goods/edit.vue'),
  list: path.join(root, 'src/views/goods/index.vue')
}

const read = (file) => fs.readFileSync(file, 'utf8')

const assertIncludes = (content, tokens, label, failures) => {
  tokens.forEach((token) => {
    if (!content.includes(token)) {
      failures.push(`${label} missing token: ${token}`)
    }
  })
}

const add = read(files.add)
const edit = read(files.edit)
const list = read(files.list)
const sharedFormTokens = [
  'qualitySummary',
  'blockingQualityItems',
  'riskQualityItems',
  'previewMode',
  'previewImages',
  'handleSaveDraft',
  'handlePublish',
  'assertPublishQuality',
  '保存草稿',
  '发布质量',
  '前台预览',
  '商品卡片',
  '详情首屏',
  '名称',
  '分类',
  '价格',
  '库存',
  '主图',
  '运费',
  '描述',
  '服务承诺',
  '视频'
]
const failures = []

assertIncludes(add, sharedFormTokens, 'goods/add.vue', failures)
assertIncludes(edit, sharedFormTokens, 'goods/edit.vue', failures)
assertIncludes(list, ['validateGoodsQuality', 'handlePreviewQuality', 'handleStatusChange', 'blockingQualityItems', '风险项', '去完善'], 'goods/index.vue', failures)

if (!/handleSaveDraft[\s\S]*addGoods/.test(add)) {
  failures.push('goods/add.vue must allow draft save through addGoods without assertPublishQuality')
}

if (!/handlePublish[\s\S]*assertPublishQuality[\s\S]*addGoods/.test(add)) {
  failures.push('goods/add.vue must run assertPublishQuality before publish submit')
}

if (!/handleSaveDraft[\s\S]*updateGoods/.test(edit)) {
  failures.push('goods/edit.vue must allow draft save through updateGoods without assertPublishQuality')
}

if (!/handlePublish[\s\S]*assertPublishQuality[\s\S]*updateGoods/.test(edit)) {
  failures.push('goods/edit.vue must run assertPublishQuality before publish submit')
}

if (!/handleStatusChange[\s\S]*validateGoodsQuality[\s\S]*updateGoodsStatus/.test(list)) {
  failures.push('goods/index.vue must validate goods quality before updateGoodsStatus when listing goods')
}

if (failures.length > 0) {
  console.error('Goods quality contract failed:')
  failures.forEach((failure) => console.error(`- ${failure}`))
  process.exit(1)
}

console.log('Goods quality contract passed')
