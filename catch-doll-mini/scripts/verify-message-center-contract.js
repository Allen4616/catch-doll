import fs from 'node:fs'
import path from 'node:path'
import { fileURLToPath } from 'node:url'

const __dirname = path.dirname(fileURLToPath(import.meta.url))
const miniRoot = path.resolve(__dirname, '..')

function read(file) {
  return fs.readFileSync(file, 'utf8')
}

function exists(file) {
  return fs.existsSync(file)
}

function pageFile(pagePath) {
  return path.join(miniRoot, 'src', `${pagePath}.vue`)
}

const pagesJsonPath = path.join(miniRoot, 'src/pages.json')
const packageJsonPath = path.join(miniRoot, 'package.json')
const apiPath = path.join(miniRoot, 'src/utils/api.js')
const mineVuePath = pageFile('pages/mine/mine')
const listVuePath = pageFile('pages/message/list')
const detailVuePath = pageFile('pages/message/detail')

let pagesConfig
let packageConfig
try {
  pagesConfig = JSON.parse(read(pagesJsonPath))
  packageConfig = JSON.parse(read(packageJsonPath))
} catch (error) {
  console.error(`FAIL JSON config is valid: ${error.message}`)
  process.exit(1)
}

const registeredPages = new Set((pagesConfig.pages || []).map((page) => page.path))
const apiSource = exists(apiPath) ? read(apiPath) : ''
const mineSource = exists(mineVuePath) ? read(mineVuePath) : ''
const listSource = exists(listVuePath) ? read(listVuePath) : ''
const detailSource = exists(detailVuePath) ? read(detailVuePath) : ''

const checks = [
  {
    name: 'package.json exposes npm run test:message-center',
    pass: packageConfig.scripts?.['test:message-center'] === 'node scripts/verify-message-center-contract.js'
  },
  {
    name: 'pages.json registers message list and detail pages',
    pass: registeredPages.has('pages/message/list') && registeredPages.has('pages/message/detail')
  },
  {
    name: 'message page files exist',
    pass: exists(listVuePath) && exists(detailVuePath)
  },
  {
    name: 'api.js wraps backend message endpoints',
    pass: [
      'messageList',
      'messageDetail',
      'markMessageRead',
      'markAllMessagesRead',
      'deleteMessage',
      '/message/list',
      '/message/detail/',
      '/message/read/',
      '/message/readAll',
      '/message/delete/'
    ].every((token) => apiSource.includes(token))
  },
  {
    name: 'mine page message entry navigates to message center instead of coming soon',
    pass: mineSource.includes('/pages/message/list') &&
      mineSource.includes('messageUnreadCount') &&
      !/showComingSoon\(['"`]消息['"`]\)/.test(mineSource)
  },
  {
    name: 'message list supports all/read filters, pagination, refresh and status states',
    pass: [
      '全部',
      '未读',
      '已读',
      '系统通知',
      '订单通知',
      '售后通知',
      '活动通知',
      'isRead',
      'messageType',
      'onPullDownRefresh',
      'onReachBottom',
      'loadMessages',
      'loading',
      'errorMessage',
      'emptyState'
    ].every((token) => listSource.includes(token))
  },
  {
    name: 'message list supports read all, single read and delete with confirmation',
    pass: [
      '全部已读',
      '所有未读消息',
      '标记已读',
      '删除',
      'markMessageRead',
      'markAllMessagesRead',
      'deleteMessage',
      'showModal'
    ].every((token) => listSource.includes(token))
  },
  {
    name: 'message list gates unauthenticated access and has recoverable empty/error states',
    pass: [
      'requireLogin',
      '登录后查看消息',
      '消息加载失败，请检查网络后重试',
      '重新加载',
      '暂无消息',
      '暂无未读消息'
    ].every((token) => listSource.includes(token))
  },
  {
    name: 'message detail loads detail, auto marks read and handles business links safely',
    pass: [
      'messageDetail',
      'markMessageRead',
      '查看关联内容',
      'linkType',
      'linkId',
      '/pages/order/detail',
      '/pages/goods/detail',
      '/pages/order/list?status=5',
      '/pages/index/index'
    ].every((token) => detailSource.includes(token))
  },
  {
    name: 'message detail supports order, refund, coupon and activity link types',
    pass: [
      'linkType === 1',
      'linkType === 2',
      'linkType === 3',
      'linkType === 4',
      'linkType === 5',
      '售后进度',
      '优惠券权益',
      '活动专区'
    ].every((token) => detailSource.includes(token))
  },
  {
    name: 'message pages include unknown and blank field fallbacks',
    pass: [
      '未知消息',
      '暂无内容',
      '系统通知',
      'formatTime',
      'normalizeMessage'
    ].every((token) => `${listSource}\n${detailSource}`.includes(token))
  }
]

const failures = checks.filter((check) => !check.pass)

if (failures.length > 0) {
  for (const failure of failures) {
    console.error(`FAIL ${failure.name}`)
  }
  process.exit(1)
}

console.log(`Validated ${checks.length} mini-program message center contract checks.`)
