import fs from 'node:fs'
import path from 'node:path'
import { fileURLToPath } from 'node:url'

const __dirname = path.dirname(fileURLToPath(import.meta.url))
const miniRoot = path.resolve(__dirname, '..')

function read(file) {
  return fs.readFileSync(file, 'utf8')
}

const detail = read(path.join(miniRoot, 'src/pages/goods/detail.vue'))
const packageJson = JSON.parse(read(path.join(miniRoot, 'package.json')))

const checks = [
  {
    name: 'goods detail uses a media gallery with video support',
    pass: detail.includes('mediaList') &&
      detail.includes('<swiper') &&
      detail.includes('<video') &&
      detail.includes('videoUrl')
  },
  {
    name: 'goods detail exposes quantity state and stepper controls',
    pass: detail.includes('const quantity = ref(1)') &&
      detail.includes('decreaseQuantity') &&
      detail.includes('increaseQuantity') &&
      detail.includes('onQuantityInput') &&
      detail.includes('maxQuantity')
  },
  {
    name: 'goods detail disables purchase actions when sold out or stock is insufficient',
    pass: detail.includes('isSoldOut') &&
      detail.includes('canPurchase') &&
      detail.includes('disabled') &&
      detail.includes('库存不足')
  },
  {
    name: 'add cart and buy now use the selected quantity',
    pass: /api\.addCart\(\{\s*goodsId:[\s\S]*quantity:\s*quantity\.value[\s\S]*\}\)/.test(detail) &&
      /checkoutDraft[\s\S]*quantity:\s*quantity\.value/.test(detail) &&
      !/quantity:\s*1/.test(detail)
  },
  {
    name: 'goods detail shows service promises and stock hints',
    pass: detail.includes('servicePromises') &&
      detail.includes('stockHint') &&
      detail.includes('售后') &&
      detail.includes('库存')
  },
  {
    name: 'goods detail requires selected SKU when multiple specs exist',
    pass: detail.includes('skuList') &&
      detail.includes('selectedSku') &&
      detail.includes('selectSku') &&
      detail.includes('请选择商品规格') &&
      /skuId:\s*selectedSku\.value\?\.id/.test(detail)
  },
  {
    name: 'goods detail validates name and positive price before checkout',
    pass: detail.includes('isValidPrice') &&
      detail.includes('商品价格异常') &&
      detail.includes('商品名称异常') &&
      /Number\(displayPrice\.value\)\s*>\s*0/.test(detail)
  },
  {
    name: 'goods detail loads compatible related recommendations',
    pass: detail.includes('recommendList') &&
      detail.includes('loadRecommendations') &&
      detail.includes('api.goodsList') &&
      detail.includes('openRecommend')
  },
  {
    name: 'package exposes the goods detail contract script',
    pass: packageJson.scripts?.['test:goods-detail'] === 'node scripts/verify-goods-detail-contract.js'
  }
]

const failures = checks.filter((check) => !check.pass)

if (failures.length > 0) {
  for (const failure of failures) {
    console.error(`FAIL ${failure.name}`)
  }
  process.exit(1)
}

console.log(`Validated ${checks.length} goods detail enhancement contract checks.`)
