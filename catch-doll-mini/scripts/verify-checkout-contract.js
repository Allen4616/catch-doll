import fs from 'node:fs'
import path from 'node:path'
import { fileURLToPath } from 'node:url'

const __dirname = path.dirname(fileURLToPath(import.meta.url))
const miniRoot = path.resolve(__dirname, '..')
const repoRoot = path.resolve(miniRoot, '..')

function read(file) {
  return fs.readFileSync(file, 'utf8')
}

function exists(file) {
  return fs.existsSync(file)
}

const miniPages = JSON.parse(read(path.join(miniRoot, 'src/pages.json')))
const serverPaymentService = read(path.join(repoRoot, 'catch-doll-server/src/main/java/com/catchdoll/server/service/PaymentApplicationService.java'))
const miniCart = read(path.join(miniRoot, 'src/pages/cart/cart.vue'))
const miniGoods = read(path.join(miniRoot, 'src/pages/goods/detail.vue'))
const miniAddress = read(path.join(miniRoot, 'src/pages/address/list.vue'))
const miniConfirm = read(path.join(miniRoot, 'src/pages/order/confirm.vue'))
const miniApi = read(path.join(miniRoot, 'src/utils/api.js'))

const checks = [
  {
    name: 'UniApp mini-program registers an order confirmation page',
    pass: miniPages.pages.some(page => page.path === 'pages/order/confirm') &&
      exists(path.join(miniRoot, 'src/pages/order/confirm.vue'))
  },
  {
    name: 'UniApp mini-program has a local default API base URL for WeChat DevTools',
    pass: miniApi.includes('http://127.0.0.1:8080/api')
  },
  {
    name: 'UniApp cart checkout stores a checkout draft and navigates to confirmation',
    pass: miniCart.includes('checkoutDraft') &&
      miniCart.includes('/pages/order/confirm') &&
      !/const checkout = async[\s\S]*api\.createOrder/.test(miniCart)
  },
  {
    name: 'UniApp buy-now checkout stores a checkout draft and navigates to confirmation',
    pass: miniGoods.includes('checkoutDraft') &&
      miniGoods.includes('/pages/order/confirm') &&
      !/const buyNow = async[\s\S]*api\.createOrder/.test(miniGoods)
  },
  {
    name: 'UniApp address page supports checkout selection and return flow',
    pass: miniAddress.includes('selectMode') &&
      miniAddress.includes('checkoutAddress') &&
      miniAddress.includes('selectAddress') &&
      miniAddress.includes('navigateBack')
  },
  {
    name: 'UniApp payment API uses the unified payment endpoints',
    pass: miniApi.includes('/pay/wechat/create') &&
      miniApi.includes('/pay/mock/success') &&
      !miniApi.includes("url: '/order/pay'")
  },
  {
    name: 'UniApp confirmation page explains split-order checkout before submit',
    pass: miniConfirm.includes('isSplitOrder') &&
      miniConfirm.includes('shopCount') &&
      miniConfirm.includes('split-order')
  },
  {
    name: 'UniApp confirmation page supports payment type and buyer remark',
    pass: miniConfirm.includes('payType') &&
      miniConfirm.includes('buyerRemark') &&
      miniConfirm.includes('remark:')
  },
  {
    name: 'UniApp confirmation page exposes recoverable submit errors',
    pass: miniConfirm.includes('submitError') &&
      miniConfirm.includes('retrySubmit') &&
      miniConfirm.includes('submit-error')
  },
  {
    name: 'UniApp confirmation page disables coupons consistently for split orders',
    pass: miniConfirm.includes('canUseCoupon') &&
      miniConfirm.includes('effectiveDiscountAmount') &&
      miniConfirm.includes('watch(isSplitOrder') &&
      miniConfirm.includes('跨店订单暂不使用整单优惠券') &&
      /const discountAmount = computed\(\(\) => effectiveDiscountAmount/.test(miniConfirm)
  },
  {
    name: 'UniApp confirmation page prevents duplicate submit taps',
    pass: miniConfirm.includes('const submitting = ref(false)') &&
      miniConfirm.includes(':disabled="submitting"') &&
      miniConfirm.includes('submitting.value = true') &&
      miniConfirm.includes('submitting.value = false') &&
      miniConfirm.includes('提交中')
  },
  {
    name: 'payment creation response marks mock versus real payment mode',
    pass: serverPaymentService.includes('paymentMode') &&
      serverPaymentService.includes('mockPayment') &&
      serverPaymentService.includes('mockEnabled')
  }
]

const failures = checks.filter((check) => !check.pass)

if (failures.length > 0) {
  for (const failure of failures) {
    console.error(`FAIL ${failure.name}`)
  }
  process.exit(1)
}

console.log(`Validated ${checks.length} checkout experience contract checks.`)
