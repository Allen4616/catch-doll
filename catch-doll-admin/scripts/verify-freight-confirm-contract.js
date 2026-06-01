import fs from 'node:fs'
import path from 'node:path'
import { fileURLToPath } from 'node:url'

const __dirname = path.dirname(fileURLToPath(import.meta.url))
const projectRoot = path.resolve(__dirname, '..')
const orderApiSource = fs.readFileSync(path.join(projectRoot, 'src/api/order.js'), 'utf8')
const merchantOrdersSource = fs.readFileSync(path.join(projectRoot, 'src/views/merchant/orders.vue'), 'utf8')

const checks = [
  {
    name: 'order API exposes confirmFreight',
    pass: orderApiSource.includes('confirmFreight') && orderApiSource.includes("url: '/order/freight/confirm'")
  },
  {
    name: 'merchant orders can handle pending freight confirm orders',
    pass: merchantOrdersSource.includes('orderStatus === 7') && merchantOrdersSource.includes('openFreight')
  },
  {
    name: 'merchant orders provide a freight amount input',
    pass: merchantOrdersSource.includes('freightForm.freightAmount') && merchantOrdersSource.includes('el-input-number')
  },
  {
    name: 'merchant orders submit freight confirmation',
    pass: merchantOrdersSource.includes('submitFreight') && merchantOrdersSource.includes('confirmFreight')
  }
]

const failures = checks.filter((check) => !check.pass)

if (failures.length > 0) {
  for (const failure of failures) {
    console.error(`FAIL ${failure.name}`)
  }
  process.exit(1)
}

console.log(`Validated ${checks.length} merchant freight confirmation contract checks.`)
