import fs from 'node:fs'
import path from 'node:path'
import { fileURLToPath } from 'node:url'

const __dirname = path.dirname(fileURLToPath(import.meta.url))
const projectRoot = path.resolve(__dirname, '..')

const read = (relativePath) => fs.readFileSync(path.join(projectRoot, relativePath), 'utf8')

const apiSource = read('src/api/merchant.js')
const accountSource = read('src/views/merchant/account.vue')
const auditSource = read('src/views/withdraw-audit/index.vue')

const checks = [
  {
    name: 'merchant API exposes withdraw apply and fund query endpoints',
    pass: apiSource.includes("url: '/merchant/account'") &&
      apiSource.includes("url: '/merchant/account/flow'") &&
      apiSource.includes("url: '/merchant/withdraw/apply'")
  },
  {
    name: 'admin API exposes withdraw audit paid and failed actions',
    pass: apiSource.includes("url: '/merchant/admin/withdraw/list'") &&
      apiSource.includes("url: '/merchant/admin/withdraw/audit'") &&
      apiSource.includes("url: '/merchant/admin/withdraw/paid'") &&
      apiSource.includes("url: '/merchant/admin/withdraw/failed'")
  },
  {
    name: 'merchant account page requires payout bank fields',
    pass: accountSource.includes('form.bankName') &&
      accountSource.includes('form.bankAccount') &&
      accountSource.includes('form.accountName') &&
      accountSource.includes('applyMerchantWithdraw')
  },
  {
    name: 'merchant account page displays account balance frozen amount and flow',
    pass: accountSource.includes('account.value.balance') &&
      accountSource.includes('account.value.frozenAmount') &&
      accountSource.includes('account.value.totalWithdraw') &&
      accountSource.includes('flowData')
  },
  {
    name: 'admin withdraw audit page handles approve paid and failed statuses',
    pass: auditSource.includes('auditMerchantWithdraw') &&
      auditSource.includes('confirmMerchantWithdrawPaid') &&
      auditSource.includes('markMerchantWithdrawFailed') &&
      auditSource.includes('row.status === 0') &&
      auditSource.includes('row.status === 1') &&
      auditSource.includes('[1, 3].includes(row.status)')
  }
]

const failures = checks.filter((check) => !check.pass)

if (failures.length > 0) {
  for (const failure of failures) {
    console.error(`FAIL ${failure.name}`)
  }
  process.exit(1)
}

console.log(`Validated ${checks.length} merchant fund contract checks.`)
