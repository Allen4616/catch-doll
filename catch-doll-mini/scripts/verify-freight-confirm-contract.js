import fs from 'node:fs'
import path from 'node:path'
import { fileURLToPath } from 'node:url'

const __dirname = path.dirname(fileURLToPath(import.meta.url))
const projectRoot = path.resolve(__dirname, '..')
const orderDetailSource = fs.readFileSync(path.join(projectRoot, 'src/pages/order/detail.vue'), 'utf8')

const checks = [
  {
    name: 'order detail renders pending freight notice',
    pass: orderDetailSource.includes('order.orderStatus === 7') && orderDetailSource.includes('等待商家确认运费')
  },
  {
    name: 'pending freight confirm orders do not show the payment panel',
    pass: orderDetailSource.includes('const canOnlinePay = computed') &&
      orderDetailSource.includes('order.value.orderStatus === 0') &&
      !orderDetailSource.includes('order.value.orderStatus === 7 && canOnlinePay') &&
      orderDetailSource.includes('if (order.value.orderStatus === 7)') &&
      orderDetailSource.includes('等待商家确认运费')
  },
  {
    name: 'public transfer review orders only show voucher status',
    pass: orderDetailSource.includes('order.value.orderStatus === 8 && order.value.payStatus === 5') &&
      orderDetailSource.includes('publicTransferStatusText') &&
      orderDetailSource.includes('canOnlinePay') &&
      !orderDetailSource.includes('order.value.orderStatus === 8 && order.value.payType !== 3')
  },
  {
    name: 'order detail shows freight amount after merchant confirmation',
    pass: orderDetailSource.includes('运费') && orderDetailSource.includes('order.freight')
  }
]

const failures = checks.filter((check) => !check.pass)

if (failures.length > 0) {
  for (const failure of failures) {
    console.error(`FAIL ${failure.name}`)
  }
  process.exit(1)
}

console.log(`Validated ${checks.length} mini-program freight confirmation contract checks.`)
