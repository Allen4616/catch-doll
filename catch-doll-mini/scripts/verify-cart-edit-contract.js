import fs from 'node:fs'
import path from 'node:path'
import { fileURLToPath } from 'node:url'

const __dirname = path.dirname(fileURLToPath(import.meta.url))
const miniRoot = path.resolve(__dirname, '..')

function read(file) {
  return fs.readFileSync(file, 'utf8')
}

const cart = read(path.join(miniRoot, 'src/pages/cart/cart.vue'))
const pkg = JSON.parse(read(path.join(miniRoot, 'package.json')))

const script = cart.match(/<script setup>([\s\S]*?)<\/script>/)?.[1] || ''
const template = cart.match(/<template>([\s\S]*?)<\/template>/)?.[1] || ''
const style = cart.match(/<style scoped>([\s\S]*?)<\/style>/)?.[1] || ''

const checks = [
  {
    name: 'package.json exposes test:cart-edit',
    pass: pkg.scripts?.['test:cart-edit'] === 'node scripts/verify-cart-edit-contract.js'
  },
  {
    name: 'cart page keeps selected cart ids as the selection source of truth',
    pass: script.includes('selectedCartIds') && script.includes('selectedItems')
  },
  {
    name: 'cart page derives valid items and prevents invalid or sold-out items from being selected',
    pass: /validItems\s*=\s*computed/.test(script) &&
      /isItemSelectable/.test(script) &&
      /invalid|sold|售罄|失效|库存不足/.test(cart)
  },
  {
    name: 'select all only applies to valid checkout items',
    pass: /toggleSelectAll[\s\S]*validItems\.value\.map/.test(script) &&
      !/toggleSelectAll[\s\S]*cartItems\.value\.map\(item => item\.id\)/.test(script)
  },
  {
    name: 'quantity stepper is rendered with plus and minus actions',
    pass: /changeQuantity\(item,\s*-1\)/.test(template) &&
      /changeQuantity\(item,\s*1\)/.test(template)
  },
  {
    name: 'quantity update enforces minimum 1 and stock upper bound before API update',
    pass: /changeQuantity/.test(script) &&
      /nextQuantity\s*<\s*1|nextQuantity\s*<=\s*0/.test(script) &&
      /getItemStock/.test(script) &&
      /库存/.test(script)
  },
  {
    name: 'quantity update persists through api.updateCart before local state changes',
    pass: /await\s+api\.updateCart\(\{\s*id:\s*item\.id,\s*quantity:\s*nextQuantity\s*\}\)/.test(script) &&
      /updatingItemIds/.test(script)
  },
  {
    name: 'delete action requires a second confirmation before api.deleteCart',
    pass: /uni\.showModal/.test(script) &&
      /confirm/i.test(script) &&
      /api\.deleteCart/.test(script)
  },
  {
    name: 'checkout draft only contains selected valid items and cartItemIds',
    pass: /selectedItems\s*=\s*computed\(\(\)\s*=>[\s\S]*isItemSelectable/.test(script) &&
      /cartItemIds/.test(script) &&
      /source:\s*'cart'/.test(script)
  },
  {
    name: 'empty cart exposes category and home entry points',
    pass: template.includes('goCategory') &&
      template.includes('goHome') &&
      template.includes('/pages/category/category') === false &&
      script.includes("uni.switchTab({ url: '/pages/category/category' })") &&
      script.includes("uni.switchTab({ url: '/pages/index/index' })")
  },
  {
    name: 'footer and content keep bottom safe-area spacing',
    pass: /env\(safe-area-inset-bottom\)/.test(style) &&
      /padding-bottom:\s*(?:1[6-9]\d|[2-9]\d{2})rpx/.test(style)
  }
]

const failures = checks.filter((check) => !check.pass)

if (failures.length > 0) {
  for (const failure of failures) {
    console.error(`FAIL ${failure.name}`)
  }
  process.exit(1)
}

console.log(`Validated ${checks.length} cart edit contract checks.`)
