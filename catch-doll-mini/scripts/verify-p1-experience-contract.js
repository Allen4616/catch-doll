import fs from 'node:fs'
import path from 'node:path'
import { fileURLToPath } from 'node:url'

const __dirname = path.dirname(fileURLToPath(import.meta.url))
const miniRoot = path.resolve(__dirname, '..')
const repoRoot = path.resolve(miniRoot, '..')
const serverRoot = path.join(repoRoot, 'catch-doll-server')

function read(file) {
  return fs.readFileSync(file, 'utf8')
}

const miniApi = read(path.join(miniRoot, 'src/utils/api.js'))
const miniCart = read(path.join(miniRoot, 'src/pages/cart/cart.vue'))
const miniAddress = read(path.join(miniRoot, 'src/pages/address/list.vue'))
const miniConfirm = read(path.join(miniRoot, 'src/pages/order/confirm.vue'))
const orderCreateRequest = read(path.join(serverRoot, 'src/main/java/com/catchdoll/server/dto/order/OrderCreateRequest.java'))
const orderService = read(path.join(serverRoot, 'src/main/java/com/catchdoll/server/service/OrderService.java'))

const checks = [
  {
    name: 'mini api exposes available coupon and address update APIs',
    pass: miniApi.includes('/coupon/available') &&
      miniApi.includes('/address/update') &&
      miniApi.includes('/address/delete')
  },
  {
    name: 'server order creation accepts and applies a user coupon',
    pass: orderCreateRequest.includes('userCouponId') &&
      orderService.includes('UserCouponService') &&
      orderService.includes('applyCoupon') &&
      orderService.includes('discountAmount') &&
      orderService.includes('setOrderId(order.getId())')
  },
  {
    name: 'mini confirmation page loads and selects available coupons',
    pass: miniConfirm.includes('availableCoupons') &&
      miniConfirm.includes('selectedCoupon') &&
      miniConfirm.includes('discountAmount') &&
      miniConfirm.includes('userCouponId')
  },
  {
    name: 'mini cart supports selected items and select all',
    pass: miniCart.includes('selectedCartIds') &&
      miniCart.includes('toggleSelect') &&
      miniCart.includes('toggleSelectAll') &&
      miniCart.includes('selectedItems')
  },
  {
    name: 'mini address page supports edit and default address management',
    pass: miniAddress.includes('editingAddressId') &&
      miniAddress.includes('editAddress') &&
      miniAddress.includes('setDefaultAddress') &&
      miniAddress.includes('api.updateAddress')
  }
]

const failures = checks.filter((check) => !check.pass)

if (failures.length > 0) {
  for (const failure of failures) {
    console.error(`FAIL ${failure.name}`)
  }
  process.exit(1)
}

console.log(`Validated ${checks.length} P1 mini-program experience contract checks.`)
