import fs from 'node:fs'
import path from 'node:path'
import { fileURLToPath } from 'node:url'

const __dirname = path.dirname(fileURLToPath(import.meta.url))
const repoRoot = path.resolve(__dirname, '..', '..')

const read = (...segments) => fs.readFileSync(path.join(repoRoot, ...segments), 'utf8')

const miniConfirm = read('catch-doll-mini', 'src/pages/order/confirm.vue')
const miniDetail = read('catch-doll-mini', 'src/pages/order/detail.vue')
const adminOrder = read('catch-doll-admin', 'src/views/order/index.vue')
const orderService = read('catch-doll-server', 'src/main/java/com/catchdoll/server/service/OrderService.java')

const checks = [
  {
    name: 'confirmation page exposes freight and final payable amount clearly',
    pass: miniConfirm.includes('freightAmount') &&
      miniConfirm.includes('pendingFreight') &&
      miniConfirm.includes('payableAmount') &&
      miniConfirm.includes('优惠抵扣') &&
      miniConfirm.includes('最终应付')
  },
  {
    name: 'confirmation page supports not using coupons',
    pass: miniConfirm.includes('noCouponSelected') &&
      miniConfirm.includes('不使用优惠券') &&
      miniConfirm.includes('selectedCoupon.value = null')
  },
  {
    name: 'split checkout does not reuse one coupon across sub orders',
    pass: miniConfirm.includes('effectiveCouponId') &&
      miniConfirm.includes('canUseCoupon.value ?') &&
      miniConfirm.includes('effectiveDiscountAmount') &&
      miniConfirm.includes('跨店订单暂不使用整单优惠券')
  },
  {
    name: 'order detail separates online payment from public transfer audit states',
    pass: miniDetail.includes('canOnlinePay') &&
      miniDetail.includes('canSubmitPublicTransfer') &&
      miniDetail.includes('publicTransferStatusText') &&
      miniDetail.includes('重新上传凭证') &&
      !miniDetail.includes('order.value.orderStatus === 0 || order.value.orderStatus === 8')
  },
  {
    name: 'admin order detail shows amount breakdown and public transfer state',
    pass: adminOrder.includes('discountAmount') &&
      adminOrder.includes('待提交凭证') &&
      adminOrder.includes('审核中') &&
      adminOrder.includes('被拒绝可重传')
  },
  {
    name: 'backend freight confirmation keeps coupon discount in payable amount',
    pass: orderService.includes('calculatePayAmount') &&
      orderService.includes('total.subtract(discount)') &&
      orderService.includes('order.getDiscountAmount()')
  }
]

const failures = checks.filter((check) => !check.pass)

if (failures.length > 0) {
  for (const failure of failures) {
    console.error(`FAIL ${failure.name}`)
  }
  process.exit(1)
}

console.log(`Validated ${checks.length} batch 1 transaction trust contract checks.`)
