import fs from 'node:fs'
import path from 'node:path'
import { fileURLToPath } from 'node:url'

const __dirname = path.dirname(fileURLToPath(import.meta.url))
const workspaceRoot = path.resolve(__dirname, '..', '..')

const read = (...segments) => fs.readFileSync(path.join(workspaceRoot, ...segments), 'utf8')

const miniCategory = read('catch-doll-mini', 'src/pages/category/category.vue')
const miniCart = read('catch-doll-mini', 'src/pages/cart/cart.vue')
const miniAddress = read('catch-doll-mini', 'src/pages/address/list.vue')

const checks = [
  {
    name: 'UniApp category no-result state gives search recovery actions',
    pass: miniCategory.includes('popularKeywords') &&
      miniCategory.includes('clearSearch') &&
      miniCategory.includes('resetSearchFallback') &&
      miniCategory.includes('empty-actions')
  },
  {
    name: 'UniApp cart empty state can continue shopping from category page',
    pass: miniCart.includes('goCategory') &&
      miniCart.includes("'/pages/category/category'") &&
      miniCart.includes('empty-actions')
  },
  {
    name: 'UniApp address empty state highlights add-address recovery',
    pass: miniAddress.includes('empty-actions') &&
      miniAddress.includes('address-form') &&
      miniAddress.includes('新增收货地址')
  }
]

const failures = checks.filter((check) => !check.pass)

if (failures.length > 0) {
  for (const failure of failures) {
    console.error(`FAIL ${failure.name}`)
  }
  process.exit(1)
}

console.log(`Validated ${checks.length} P2 empty/search experience contract checks.`)
