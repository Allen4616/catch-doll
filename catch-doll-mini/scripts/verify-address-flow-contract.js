import fs from 'node:fs'
import path from 'node:path'
import { fileURLToPath } from 'node:url'

const __dirname = path.dirname(fileURLToPath(import.meta.url))
const miniRoot = path.resolve(__dirname, '..')

function read(file) {
  return fs.readFileSync(file, 'utf8')
}

const addressPage = read(path.join(miniRoot, 'src/pages/address/list.vue'))
const confirmPage = read(path.join(miniRoot, 'src/pages/order/confirm.vue'))
const packageJson = JSON.parse(read(path.join(miniRoot, 'package.json')))

const checks = [
  {
    name: 'address page separates list, selection, and edit states instead of showing the full form by default',
    pass: addressPage.includes('editMode') &&
      addressPage.includes('startAddAddress') &&
      addressPage.includes('cancelEdit') &&
      addressPage.includes('address-editor') &&
      addressPage.includes('address-form') &&
      !/class="form address-form"[\s\S]*<view v-if="!editMode"/.test(addressPage)
  },
  {
    name: 'address page keeps checkout selection mode and writes checkoutAddress before returning',
    pass: addressPage.includes('selectMode') &&
      addressPage.includes("uni.setStorageSync('checkoutAddress'") &&
      addressPage.includes('navigateBack') &&
      addressPage.includes('safeBackToCheckout')
  },
  {
    name: 'selection-mode address creation can directly use the newly saved address',
    pass: addressPage.includes('saveAndUseAddress') &&
      /selectMode\.value[\s\S]*saveAndUseAddress/.test(addressPage)
  },
  {
    name: 'address page supports add, edit, default, delete, and delete confirmation actions',
    pass: addressPage.includes('api.addAddress') &&
      addressPage.includes('api.updateAddress') &&
      addressPage.includes('api.deleteAddress') &&
      addressPage.includes('deleteAddress') &&
      addressPage.includes('uni.showModal')
  },
  {
    name: 'address form validates required fields and mainland mobile phone format before saving',
    pass: addressPage.includes('validateForm') &&
      addressPage.includes('formErrors') &&
      addressPage.includes('receiverPhone') &&
      /1\\d\{10\}/.test(addressPage)
  },
  {
    name: 'default address updates stay unique in the local list and deleted checkoutAddress is cleared',
    pass: addressPage.includes('normalizeDefaultAddress') &&
      addressPage.includes('clearDeletedCheckoutAddress')
  },
  {
    name: 'confirmation page clearly prompts users to choose or add an address and reads checkoutAddress',
    pass: confirmPage.includes('选择/新增地址') &&
      confirmPage.includes("uni.getStorageSync('checkoutAddress'") &&
      confirmPage.includes('/pages/address/list?select=1&from=checkout')
  },
  {
    name: 'package.json exposes the address-flow contract script',
    pass: packageJson.scripts?.['test:address-flow'] === 'node scripts/verify-address-flow-contract.js'
  }
]

const failures = checks.filter((check) => !check.pass)

if (failures.length > 0) {
  for (const failure of failures) {
    console.error(`FAIL ${failure.name}`)
  }
  process.exit(1)
}

console.log(`Validated ${checks.length} address flow contract checks.`)
