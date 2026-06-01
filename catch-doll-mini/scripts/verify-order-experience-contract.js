import fs from 'node:fs'
import path from 'node:path'
import { fileURLToPath } from 'node:url'

const __dirname = path.dirname(fileURLToPath(import.meta.url))
const miniRoot = path.resolve(__dirname, '..')

function read(file) {
  return fs.readFileSync(path.join(miniRoot, file), 'utf8')
}

const orderList = read('src/pages/order/list.vue')
const orderDetail = read('src/pages/order/detail.vue')
const miniApi = read('src/utils/api.js')

const checks = [
  {
    name: 'order list exposes primary action mapping by order and pay status',
    pass: orderList.includes('getOrderPrimaryAction') &&
      orderList.includes('payStatus') &&
      orderList.includes('重新上传凭证') &&
      orderList.includes('等待商家确认') &&
      orderList.includes('确认收货')
  },
  {
    name: 'order list primary action is clickable without card click bubbling',
    pass: orderList.includes('@click.stop') &&
      orderList.includes('handlePrimaryAction')
  },
  {
    name: 'order detail renders status header and timeline structure',
    pass: orderDetail.includes('status-head-card') &&
      orderDetail.includes('order-timeline') &&
      orderDetail.includes('timelineNodes') &&
      orderDetail.includes('timeline-node')
  },
  {
    name: 'order detail loads order log API through wrapper or direct endpoint',
    pass: miniApi.includes('orderLog') ||
      orderDetail.includes('api.orderLog') ||
      orderDetail.includes('/order/log/')
  },
  {
    name: 'order detail provides fallback timeline nodes when logs are unavailable',
    pass: orderDetail.includes('buildFallbackTimeline') &&
      orderDetail.includes('订单创建') &&
      orderDetail.includes('状态记录暂不可用')
  },
  {
    name: 'order detail consumes focus query from list primary actions',
    pass: orderList.includes('focus=') &&
      orderDetail.includes('focusTarget') &&
      orderDetail.includes('options.focus') &&
      (orderDetail.includes('scrollIntoView') || orderDetail.includes('focused-action'))
  },
  {
    name: 'confirm receive requires an explicit user confirmation',
    pass: orderDetail.includes('uni.showModal') &&
      orderDetail.includes('确认收货') &&
      orderDetail.includes('api.confirmOrder')
  },
  {
    name: 'voucher reupload flow explains the next submit step',
    pass: orderDetail.includes('凭证已选择') &&
      orderDetail.includes('请继续点击提交凭证')
  }
]

const failures = checks.filter((check) => !check.pass)

if (failures.length > 0) {
  for (const failure of failures) {
    console.error(`FAIL ${failure.name}`)
  }
  process.exit(1)
}

console.log(`Validated ${checks.length} order experience contract checks.`)
