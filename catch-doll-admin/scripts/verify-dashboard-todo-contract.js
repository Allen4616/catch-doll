import fs from 'node:fs'
import path from 'node:path'
import { fileURLToPath } from 'node:url'

const __dirname = path.dirname(fileURLToPath(import.meta.url))
const projectRoot = path.resolve(__dirname, '..')
const dashboardSource = fs.readFileSync(path.join(projectRoot, 'src/views/dashboard/index.vue'), 'utf8')
const orderSource = fs.readFileSync(path.join(projectRoot, 'src/views/order/index.vue'), 'utf8')
const serverStatSource = fs.readFileSync(path.join(projectRoot, '../catch-doll-server/src/main/java/com/catchdoll/server/controller/AdminStatController.java'), 'utf8')

const checks = [
  {
    name: 'server dashboard todo exposes critical fulfillment queues',
    pass: serverStatSource.includes('pendingShipmentCount') &&
      serverStatSource.includes('pendingCollectionConfirmCount') &&
      serverStatSource.includes('pendingFreightConfirmCount') &&
      serverStatSource.includes('pendingRefundCount')
  },
  {
    name: 'admin dashboard surfaces freight, collection, shipment, and refund todos',
    pass: dashboardSource.includes('pendingFreightConfirmCount') &&
      dashboardSource.includes('pendingCollectionConfirmCount') &&
      dashboardSource.includes('pendingShipmentCount') &&
      dashboardSource.includes('pendingRefundCount') &&
      dashboardSource.includes('todoCards')
  },
  {
    name: 'admin dashboard todo cards can jump to filtered order queues',
    pass: dashboardSource.includes("goOrderQueue") &&
      dashboardSource.includes("orderStatus: 7") &&
      dashboardSource.includes("orderStatus: 8") &&
      dashboardSource.includes("orderStatus: 1") &&
      dashboardSource.includes("orderStatus: 5")
  },
  {
    name: 'admin order page highlights priority fulfillment queues',
    pass: orderSource.includes('priorityTabs') &&
      orderSource.includes('pendingFreightConfirmCount') &&
      orderSource.includes('pendingCollectionConfirmCount') &&
      orderSource.includes('pendingRefundCount')
  }
]

const failures = checks.filter((check) => !check.pass)

if (failures.length > 0) {
  for (const failure of failures) {
    console.error(`FAIL ${failure.name}`)
  }
  process.exit(1)
}

console.log(`Validated ${checks.length} admin dashboard todo contract checks.`)
