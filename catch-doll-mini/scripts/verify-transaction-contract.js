import fs from 'node:fs'
import path from 'node:path'
import { fileURLToPath } from 'node:url'

const __dirname = path.dirname(fileURLToPath(import.meta.url))
const projectRoot = path.resolve(__dirname, '..')
const apiSource = fs.readFileSync(path.join(projectRoot, 'src/utils/api.js'), 'utf8')
const orderDetailSource = fs.readFileSync(path.join(projectRoot, 'src/pages/order/detail.vue'), 'utf8')

const checks = [
  {
    name: 'online payment creates a WeChat payment order',
    pass: apiSource.includes("url: '/pay/wechat/create'")
  },
  {
    name: 'online payment does not directly mark an order as paid',
    pass: !apiSource.includes("url: '/order/pay'")
  },
  {
    name: 'mock payment success contract is available for test environments',
    pass: apiSource.includes("url: '/pay/mock/success'")
  },
  {
    name: 'order detail invokes the WeChat mini-program payment bridge',
    pass: orderDetailSource.includes('uni.requestPayment')
  },
  {
    name: 'public transfer voucher submission remains available',
    pass: apiSource.includes("url: '/order/public-transfer/submit'")
  }
]

const failures = checks.filter((check) => !check.pass)

if (failures.length > 0) {
  for (const failure of failures) {
    console.error(`FAIL ${failure.name}`)
  }
  process.exit(1)
}

console.log(`Validated ${checks.length} mini-program transaction contract checks.`)
